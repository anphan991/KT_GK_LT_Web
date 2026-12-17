package lt_web.model;

import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.util.ValidationUtil_24162004;

import java.math.BigDecimal;
import java.util.List;

public class DashboardSummary_24162004 {

    private final BigDecimal totalIncome;
    private final BigDecimal totalExpense;
    private final BigDecimal netCashFlow;
    private final BigDecimal totalWalletBalance;
    private final BigDecimal budgetLimit;
    private final int budgetUsagePercent;
    private final long totalTasks;
    private final long completedTasks;
    private final long pendingTasks;
    private final long overdueTasks;
    private final int completionPercent;
    private final List<CategoryStatItem_24162004> categoryStats;
    private final List<FinancialWallet_24162004> wallets;
    private final List<Task_24162004> filteredTasks;
    private final int incomeBarPercent;
    private final int expenseBarPercent;
    private final int savingsRatePercent;
    private final BigDecimal pendingAmountTotal;
    private final long overQuotaCount;
    private final List<Task_24162004> upcomingTasks;

    public DashboardSummary_24162004(BigDecimal totalIncome,
                                     BigDecimal totalExpense,
                                     BigDecimal netCashFlow,
                                     BigDecimal totalWalletBalance,
                                     BigDecimal budgetLimit,
                                     int budgetUsagePercent,
                                     long totalTasks,
                                     long completedTasks,
                                     long pendingTasks,
                                     long overdueTasks,
                                     int completionPercent,
                                     List<CategoryStatItem_24162004> categoryStats,
                                     List<FinancialWallet_24162004> wallets,
                                     List<Task_24162004> filteredTasks,
                                     int incomeBarPercent,
                                     int expenseBarPercent,
                                     int savingsRatePercent,
                                     BigDecimal pendingAmountTotal,
                                     long overQuotaCount,
                                     List<Task_24162004> upcomingTasks) {
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
        this.netCashFlow = netCashFlow;
        this.totalWalletBalance = totalWalletBalance;
        this.budgetLimit = budgetLimit;
        this.budgetUsagePercent = budgetUsagePercent;
        this.totalTasks = totalTasks;
        this.completedTasks = completedTasks;
        this.pendingTasks = pendingTasks;
        this.overdueTasks = overdueTasks;
        this.completionPercent = completionPercent;
        this.categoryStats = categoryStats;
        this.wallets = wallets;
        this.filteredTasks = filteredTasks;
        this.incomeBarPercent = incomeBarPercent;
        this.expenseBarPercent = expenseBarPercent;
        this.savingsRatePercent = savingsRatePercent;
        this.pendingAmountTotal = pendingAmountTotal != null ? pendingAmountTotal : BigDecimal.ZERO;
        this.overQuotaCount = overQuotaCount;
        this.upcomingTasks = upcomingTasks != null ? upcomingTasks : List.of();
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public String getFormattedTotalIncome() {
        return ValidationUtil_24162004.formatVnd(totalIncome);
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public String getFormattedTotalExpense() {
        return ValidationUtil_24162004.formatVnd(totalExpense);
    }

    public BigDecimal getNetCashFlow() {
        return netCashFlow;
    }

    public String getFormattedNetCashFlow() {
        return ValidationUtil_24162004.formatVnd(netCashFlow);
    }

    public BigDecimal getTotalWalletBalance() {
        return totalWalletBalance;
    }

    public String getFormattedTotalWalletBalance() {
        return ValidationUtil_24162004.formatVnd(totalWalletBalance);
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    public String getFormattedBudgetLimit() {
        return ValidationUtil_24162004.formatVnd(budgetLimit);
    }

    public int getBudgetUsagePercent() {
        return budgetUsagePercent;
    }

    public long getTotalTasks() {
        return totalTasks;
    }

    public long getCompletedTasks() {
        return completedTasks;
    }

    public long getPendingTasks() {
        return pendingTasks;
    }

    public long getOverdueTasks() {
        return overdueTasks;
    }

    public int getCompletionPercent() {
        return completionPercent;
    }

    public List<CategoryStatItem_24162004> getCategoryStats() {
        return categoryStats;
    }

    public List<FinancialWallet_24162004> getWallets() {
        return wallets;
    }

    public List<Task_24162004> getFilteredTasks() {
        return filteredTasks;
    }

    public int getIncomeBarPercent() {
        return incomeBarPercent;
    }

    public int getExpenseBarPercent() {
        return expenseBarPercent;
    }

    public int getSavingsRatePercent() {
        return savingsRatePercent;
    }

    public BigDecimal getPendingAmountTotal() {
        return pendingAmountTotal;
    }

    public String getFormattedPendingAmountTotal() {
        return ValidationUtil_24162004.formatVnd(pendingAmountTotal);
    }

    public long getOverQuotaCount() {
        return overQuotaCount;
    }

    public List<Task_24162004> getUpcomingTasks() {
        return upcomingTasks;
    }

    public long getUpcomingCount() {
        return upcomingTasks.size();
    }
}
