package lt_web.repository;

import lt_web.entity.FinancialWallet_24162004;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface FinancialWalletRepository_24162004 extends JpaRepository<FinancialWallet_24162004, Integer> {

    List<FinancialWallet_24162004> findByUserUserIdOrderByWalletIdAsc(Integer userId);

    Optional<FinancialWallet_24162004> findByWalletIdAndUserUserId(Integer walletId, Integer userId);

    @Query("SELECT w.user.userId, COUNT(w), COALESCE(SUM(w.balance), 0) FROM FinancialWallet_24162004 w GROUP BY w.user.userId")
    List<Object[]> summarizeWalletsByUser();

    void deleteByUserUserId(Integer userId);
}
