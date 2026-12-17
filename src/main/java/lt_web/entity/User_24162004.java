package lt_web.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User_24162004 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "username", length = 50, nullable = false, unique = true)
    private String username;

    @Column(name = "password_hash", length = 100, nullable = false)
    private String passwordHash;

    @Column(name = "fullname", length = 100, nullable = false)
    private String fullname;

    @Column(name = "email", length = 120, nullable = false, unique = true)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "monthly_budget_limit", precision = 15, scale = 2, nullable = false)
    private BigDecimal monthlyBudgetLimit = new BigDecimal("15000000.00");

    @Column(name = "avatar", length = 500)
    private String avatar;

    @Column(name = "role", length = 20, nullable = false)
    private String role = "USER";

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public User_24162004() {
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public BigDecimal getMonthlyBudgetLimit() {
        return monthlyBudgetLimit != null ? monthlyBudgetLimit : BigDecimal.ZERO;
    }

    public void setMonthlyBudgetLimit(BigDecimal monthlyBudgetLimit) {
        this.monthlyBudgetLimit = monthlyBudgetLimit;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isAdmin() {
        return Constant_24162004.ROLE_ADMIN.equalsIgnoreCase(role);
    }

    public String getRoleLabel() {
        return isAdmin() ? "Quản trị viên" : "Thành viên";
    }

    public String getDisplayName() {
        return ValidationUtil_24162004.isBlank(fullname) ? username : fullname;
    }

    public String getSafeAvatar() {
        return ValidationUtil_24162004.isBlank(avatar)
                ? Constant_24162004.DEFAULT_AVATAR_IMAGE
                : avatar;
    }

    public String getFormattedBudgetLimit() {
        return ValidationUtil_24162004.formatVnd(getMonthlyBudgetLimit());
    }
}
