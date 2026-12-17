package lt_web.service.impl;

import lt_web.entity.Category_24162004;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import lt_web.model.CategoryStatItem_24162004;
import lt_web.model.DashboardSummary_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.service.DashboardService_24162004;
import lt_web.util.Constant_24162004;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl_24162004 implements DashboardService_24162004 {

    private final TaskRepository_24162004 taskRepository;
    private final FinancialWalletRepository_24162004 walletRepository;

    public DashboardServiceImpl_24162004(TaskRepository_24162004 taskRepository,
                                         FinancialWalletRepository_24162004 walletRepository) {
        this.taskRepository = taskRepository;
        this.walletRepository = walletRepository;
    }

    @Override
    public DashboardSummary_24162004 buildDashboard(User_24162004 user, LocalDate startDate, LocalDate endDate) {
        List<Task_24162004> tasks = taskRepository.findByUserAndDateRange(user.getUserId(), startDate, endDate);
        List<FinancialWallet_24162004> wallets = walletRepository.findByUserUserIdOrderByWalletIdAsc(user.getUserId());

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        BigDecimal pendingAmountTotal = BigDecimal.ZERO;
        long completed = 0L;
        long pending = 0L;
        long overdue = 0L;

        Map<Integer, CategoryBucket> categoryBuckets = new LinkedHashMap<>();
        List<Task_24162004> uncompletedTasks = new ArrayList<>();

        for (Task_24162004 task : tasks) {
            if (task.isIncome()) {
                totalIncome = totalIncome.add(task.getAmount());
            } else {
                totalExpense = totalExpense.add(task.getAmount());
            }

            if (Constant_24162004.STATUS_COMPLETED.equalsIgnoreCase(task.getStatus())) {
                completed++;
            } else {
                uncompletedTasks.add(task);
                pendingAmountTotal = pendingAmountTotal.add(task.getAmount());
                if (Constant_24162004.STATUS_OVERDUE.equalsIgnoreCase(task.getStatus())) {
                    overdue++;
                } else {
                    pending++;
                }
            }

            Category_24162004 cat = task.getCategory();
            if (cat != null) {
                CategoryBucket bucket = categoryBuckets.computeIfAbsent(
                        cat.getCategoryId(), k -> new CategoryBucket(cat));
                bucket.count++;
                bucket.totalAmount = bucket.totalAmount.add(task.getAmount());
            }
        }

        BigDecimal totalWalletBalance = BigDecimal.ZERO;
        for (FinancialWallet_24162004 w : wallets) {
            totalWalletBalance = totalWalletBalance.add(w.getBalance());
        }

        BigDecimal netCashFlow = totalIncome.subtract(totalExpense);
        BigDecimal budgetLimit = user.getMonthlyBudgetLimit();
        int budgetUsagePercent = 0;
        if (budgetLimit.compareTo(BigDecimal.ZERO) > 0) {
            budgetUsagePercent = totalExpense
                    .multiply(BigDecimal.valueOf(100))
                    .divide(budgetLimit, 0, RoundingMode.HALF_UP)
                    .intValue();
        }

        int savingsRatePercent = 0;
        if (totalIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRatePercent = netCashFlow
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalIncome, 0, RoundingMode.HALF_UP)
                    .intValue();
        }

        BigDecimal totalCashVolume = totalIncome.add(totalExpense);
        int incomeBarPercent = 0;
        int expenseBarPercent = 0;
        if (totalCashVolume.compareTo(BigDecimal.ZERO) > 0) {
            incomeBarPercent = totalIncome
                    .multiply(BigDecimal.valueOf(100))
                    .divide(totalCashVolume, 0, RoundingMode.HALF_UP)
                    .intValue();
            expenseBarPercent = Math.max(0, 100 - incomeBarPercent);
        }

        long totalTasks = tasks.size();
        int completionPercent = totalTasks > 0 ? (int) Math.round((completed * 100.0) / totalTasks) : 0;

        BigDecimal maxCategoryAmount = BigDecimal.ZERO;
        for (CategoryBucket b : categoryBuckets.values()) {
            if (b.totalAmount.compareTo(maxCategoryAmount) > 0) {
                maxCategoryAmount = b.totalAmount;
            }
        }

        List<CategoryStatItem_24162004> categoryStats = new ArrayList<>();
        long overQuotaCount = 0L;
        for (CategoryBucket b : categoryBuckets.values()) {
            int sharePercent = maxCategoryAmount.compareTo(BigDecimal.ZERO) > 0
                    ? b.totalAmount.multiply(BigDecimal.valueOf(100))
                    .divide(maxCategoryAmount, 0, RoundingMode.HALF_UP)
                    .intValue()
                    : 0;
            CategoryStatItem_24162004 item = new CategoryStatItem_24162004(
                    b.category, b.count, b.totalAmount, sharePercent);
            if (item.isOverQuota()) {
                overQuotaCount++;
            }
            categoryStats.add(item);
        }
        categoryStats.sort(Comparator.comparing(CategoryStatItem_24162004::getTotalAmount).reversed());

        uncompletedTasks.sort(Comparator.comparing(Task_24162004::getDueDate));
        List<Task_24162004> upcomingTasks = uncompletedTasks.size() > 4
                ? uncompletedTasks.subList(0, 4)
                : uncompletedTasks;

        return new DashboardSummary_24162004(
                totalIncome,
                totalExpense,
                netCashFlow,
                totalWalletBalance,
                budgetLimit,
                budgetUsagePercent,
                totalTasks,
                completed,
                pending,
                overdue,
                completionPercent,
                categoryStats,
                wallets,
                tasks,
                incomeBarPercent,
                expenseBarPercent,
                savingsRatePercent,
                pendingAmountTotal,
                overQuotaCount,
                upcomingTasks
        );
    }

    private static final class CategoryBucket {
        final Category_24162004 category;
        long count;
        BigDecimal totalAmount = BigDecimal.ZERO;

        CategoryBucket(Category_24162004 category) {
            this.category = category;
        }
    }
}
