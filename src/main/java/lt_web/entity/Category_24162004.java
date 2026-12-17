package lt_web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;

import java.math.BigDecimal;

@Entity
@Table(name = "category")
public class Category_24162004 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "category_name", length = 120, nullable = false)
    private String categoryName;

    @Column(name = "category_code", length = 60, nullable = false, unique = true)
    private String categoryCode;

    @Column(name = "flow_type", length = 20, nullable = false)
    private String flowType = Constant_24162004.FLOW_EXPENSE;

    @Column(name = "icon_color", length = 30)
    private String iconColor = "#2358c4";

    @Column(name = "monthly_quota", precision = 15, scale = 2, nullable = false)
    private BigDecimal monthlyQuota = BigDecimal.ZERO;

    @Column(name = "description", length = 300)
    private String description;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User_24162004 user;

    @Transient
    private long taskCount;

    @Transient
    private BigDecimal usedAmount = BigDecimal.ZERO;

    public Category_24162004() {
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public String getFlowType() {
        return flowType;
    }

    public void setFlowType(String flowType) {
        this.flowType = flowType;
    }

    public String getIconColor() {
        return iconColor;
    }

    public void setIconColor(String iconColor) {
        this.iconColor = iconColor;
    }

    public BigDecimal getMonthlyQuota() {
        return monthlyQuota != null ? monthlyQuota : BigDecimal.ZERO;
    }

    public void setMonthlyQuota(BigDecimal monthlyQuota) {
        this.monthlyQuota = monthlyQuota;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public User_24162004 getUser() {
        return user;
    }

    public void setUser(User_24162004 user) {
        this.user = user;
    }

    public long getTaskCount() {
        return taskCount;
    }

    public void setTaskCount(long taskCount) {
        this.taskCount = taskCount;
    }

    public BigDecimal getUsedAmount() {
        return usedAmount != null ? usedAmount : BigDecimal.ZERO;
    }

    public void setUsedAmount(BigDecimal usedAmount) {
        this.usedAmount = usedAmount != null ? usedAmount : BigDecimal.ZERO;
    }

    public String getFormattedUsedAmount() {
        return ValidationUtil_24162004.formatVnd(getUsedAmount());
    }

    public int getUsagePercent() {
        BigDecimal quota = getMonthlyQuota();
        if (quota.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return getUsedAmount()
                .multiply(BigDecimal.valueOf(100))
                .divide(quota, 0, java.math.RoundingMode.HALF_UP)
                .intValue();
    }

    public boolean isOverQuota() {
        return getMonthlyQuota().compareTo(BigDecimal.ZERO) > 0
                && getUsedAmount().compareTo(getMonthlyQuota()) > 0;
    }

    public String getFormattedQuota() {
        return ValidationUtil_24162004.formatVnd(getMonthlyQuota());
    }

    public String getFlowLabel() {
        return Constant_24162004.FLOW_INCOME.equalsIgnoreCase(flowType) ? "Thu nhập" : "Chi tiêu";
    }
}
