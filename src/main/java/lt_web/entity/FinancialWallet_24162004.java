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
import lt_web.util.ValidationUtil_24162004;

import java.math.BigDecimal;

@Entity
@Table(name = "financial_wallets")
public class FinancialWallet_24162004 {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "wallet_id")
    private Integer walletId;

    @Column(name = "wallet_name", length = 100, nullable = false)
    private String walletName;

    @Column(name = "wallet_type", length = 30, nullable = false)
    private String walletType;

    @Column(name = "balance", precision = 15, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "account_ref", length = 50)
    private String accountRef;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User_24162004 user;

    @Transient
    private long taskCount;

    public FinancialWallet_24162004() {
    }

    public FinancialWallet_24162004(String walletName, String walletType, BigDecimal balance,
                                      String accountRef, User_24162004 user) {
        this.walletName = walletName;
        this.walletType = walletType;
        this.balance = balance;
        this.accountRef = accountRef;
        this.user = user;
    }

    public Integer getWalletId() {
        return walletId;
    }

    public void setWalletId(Integer walletId) {
        this.walletId = walletId;
    }

    public String getWalletName() {
        return walletName;
    }

    public void setWalletName(String walletName) {
        this.walletName = walletName;
    }

    public String getWalletType() {
        return walletType;
    }

    public void setWalletType(String walletType) {
        this.walletType = walletType;
    }

    public BigDecimal getBalance() {
        return balance != null ? balance : BigDecimal.ZERO;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getAccountRef() {
        return accountRef;
    }

    public void setAccountRef(String accountRef) {
        this.accountRef = accountRef;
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

    public String getWalletTypeLabel() {
        if ("BANK".equalsIgnoreCase(walletType)) {
            return "Ngân hàng";
        }
        if ("SAVING".equalsIgnoreCase(walletType)) {
            return "Tiết kiệm";
        }
        if ("EWALLET".equalsIgnoreCase(walletType)) {
            return "Ví điện tử";
        }
        return "Tiền mặt";
    }

    public String getFormattedBalance() {
        return ValidationUtil_24162004.formatVnd(getBalance());
    }
}
