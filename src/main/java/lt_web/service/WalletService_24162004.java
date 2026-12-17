package lt_web.service;

import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.User_24162004;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface WalletService_24162004 {

    List<FinancialWallet_24162004> findAllForUser(Integer userId);

    Optional<FinancialWallet_24162004> findByIdForUser(Integer walletId, Integer userId);

    BigDecimal calculateTotalBalance(List<FinancialWallet_24162004> wallets);

    FinancialWallet_24162004 saveWallet(Integer walletId,
                                        String walletName,
                                        String walletType,
                                        String balanceRaw,
                                        String accountRef,
                                        User_24162004 owner);

    void deleteWallet(Integer walletId, Integer userId);
}
