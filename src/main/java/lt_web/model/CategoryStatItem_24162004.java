package lt_web.model;

import lt_web.entity.Category_24162004;
import lt_web.util.ValidationUtil_24162004;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CategoryStatItem_24162004 {

    private final Category_24162004 category;
    private final long taskCount;
    private final BigDecimal totalAmount;
    private final int sharePercent;
    private final int quotaUsagePercent;

    public CategoryStatItem_24162004(Category_24162004 category, long taskCount, BigDecimal totalAmount) {
        this(category, taskCount, totalAmount, 0);
    }

    public CategoryStatItem_24162004(Category_24162004 category,
                                     long taskCount,
                                     BigDecimal totalAmount,
                                     int sharePercent) {
        this.category = category;
        this.taskCount = taskCount;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.sharePercent = Math.max(0, Math.min(100, sharePercent));
        int quotaPct = 0;
        if (category != null && category.getMonthlyQuota().compareTo(BigDecimal.ZERO) > 0) {
            quotaPct = this.totalAmount
                    .multiply(BigDecimal.valueOf(100))
                    .divide(category.getMonthlyQuota(), 0, RoundingMode.HALF_UP)
                    .intValue();
        }
        this.quotaUsagePercent = quotaPct;
    }

    public Category_24162004 getCategory() {
        return category;
    }

    public long getTaskCount() {
        return taskCount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getFormattedTotalAmount() {
        return ValidationUtil_24162004.formatVnd(totalAmount);
    }

    public int getSharePercent() {
        return sharePercent;
    }

    public int getQuotaUsagePercent() {
        return quotaUsagePercent;
    }

    public boolean isOverQuota() {
        return category != null
                && category.getMonthlyQuota().compareTo(BigDecimal.ZERO) > 0
                && totalAmount.compareTo(category.getMonthlyQuota()) > 0;
    }
}
