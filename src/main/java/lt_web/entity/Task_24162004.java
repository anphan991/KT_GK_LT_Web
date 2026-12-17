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
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "tasks")
public class Task_24162004 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Integer taskId;

    @Column(name = "task_code", length = 30, nullable = false, unique = true)
    private String taskCode;

    @Column(name = "title", length = 200, nullable = false)
    private String title;

    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "flow_type", length = 20, nullable = false)
    private String flowType = Constant_24162004.FLOW_EXPENSE;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "transaction_date")
    private LocalDate transactionDate;

    @Column(name = "status", length = 20, nullable = false)
    private String status = Constant_24162004.STATUS_PENDING;

    @Column(name = "priority", length = 20, nullable = false)
    private String priority = Constant_24162004.PRIORITY_MEDIUM;

    @Column(name = "evidence_image", length = 500)
    private String evidenceImage;

    @Column(name = "evidence_note", length = 250)
    private String evidenceNote;

    @Column(name = "description", length = 500)
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private Category_24162004 category;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "wallet_id")
    private FinancialWallet_24162004 wallet;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User_24162004 user;

    public Task_24162004() {
    }

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getTaskCode() {
        return taskCode;
    }

    public void setTaskCode(String taskCode) {
        this.taskCode = taskCode;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public BigDecimal getAmount() {
        return amount != null ? amount : BigDecimal.ZERO;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getFlowType() {
        return flowType;
    }

    public void setFlowType(String flowType) {
        this.flowType = flowType;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getEvidenceImage() {
        return evidenceImage;
    }

    public void setEvidenceImage(String evidenceImage) {
        this.evidenceImage = evidenceImage;
    }

    public String getEvidenceNote() {
        return evidenceNote;
    }

    public void setEvidenceNote(String evidenceNote) {
        this.evidenceNote = evidenceNote;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Category_24162004 getCategory() {
        return category;
    }

    public void setCategory(Category_24162004 category) {
        this.category = category;
    }

    public FinancialWallet_24162004 getWallet() {
        return wallet;
    }

    public void setWallet(FinancialWallet_24162004 wallet) {
        this.wallet = wallet;
    }

    public User_24162004 getUser() {
        return user;
    }

    public void setUser(User_24162004 user) {
        this.user = user;
    }

    public String getFormattedAmount() {
        return ValidationUtil_24162004.formatVnd(getAmount());
    }

    public String getSafeEvidencePath() {
        return ValidationUtil_24162004.isBlank(evidenceImage)
                ? Constant_24162004.DEFAULT_EVIDENCE_IMAGE
                : evidenceImage;
    }

    public boolean isIncome() {
        return Constant_24162004.FLOW_INCOME.equalsIgnoreCase(flowType);
    }

    public boolean isCompleted() {
        return Constant_24162004.STATUS_COMPLETED.equalsIgnoreCase(status);
    }

    public boolean isCustomEvidence() {
        String safe = getSafeEvidencePath();
        return !Constant_24162004.DEFAULT_EVIDENCE_IMAGE.equals(safe);
    }

    public String getCategoryColor() {
        return category != null && !ValidationUtil_24162004.isBlank(category.getIconColor())
                ? category.getIconColor()
                : "#2563eb";
    }

    public String getFlowLabel() {
        return isIncome() ? "Thu nhập" : "Chi tiêu";
    }

    public String getStatusLabel() {
        if (Constant_24162004.STATUS_COMPLETED.equalsIgnoreCase(status)) {
            return "Đã hoàn thành";
        }
        if (Constant_24162004.STATUS_OVERDUE.equalsIgnoreCase(status)) {
            return "Quá hạn";
        }
        return "Chờ thực hiện";
    }

    public String getPriorityLabel() {
        if (Constant_24162004.PRIORITY_HIGH.equalsIgnoreCase(priority)) {
            return "Cao";
        }
        if (Constant_24162004.PRIORITY_LOW.equalsIgnoreCase(priority)) {
            return "Thấp";
        }
        return "Trung bình";
    }

    public String getCategoryName() {
        return category != null ? category.getCategoryName() : "Chưa phân loại";
    }

    public String getWalletName() {
        return wallet != null ? wallet.getWalletName() : "Chưa gán ví";
    }
}
