package lt_web.service.impl;

import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.User_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.service.WalletService_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class WalletServiceImpl_24162004 implements WalletService_24162004 {

    private static final Set<String> ALLOWED_TYPES = Set.of("CASH", "BANK", "SAVING", "EWALLET");

    private final FinancialWalletRepository_24162004 walletRepository;
    private final TaskRepository_24162004 taskRepository;

    public WalletServiceImpl_24162004(FinancialWalletRepository_24162004 walletRepository,
                                      TaskRepository_24162004 taskRepository) {
        this.walletRepository = walletRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinancialWallet_24162004> findAllForUser(Integer userId) {
        List<FinancialWallet_24162004> wallets = walletRepository.findByUserUserIdOrderByWalletIdAsc(userId);
        attachTaskCounts(userId, wallets);
        return wallets;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FinancialWallet_24162004> findByIdForUser(Integer walletId, Integer userId) {
        if (walletId == null || userId == null) {
            return Optional.empty();
        }
        Optional<FinancialWallet_24162004> opt = walletRepository.findByWalletIdAndUserUserId(walletId, userId);
        opt.ifPresent(w -> w.setTaskCount(taskRepository.countByWalletWalletId(w.getWalletId())));
        return opt;
    }

    @Override
    public BigDecimal calculateTotalBalance(List<FinancialWallet_24162004> wallets) {
        BigDecimal total = BigDecimal.ZERO;
        if (wallets == null) {
            return total;
        }
        for (FinancialWallet_24162004 wallet : wallets) {
            total = total.add(wallet.getBalance());
        }
        return total;
    }

    @Override
    public FinancialWallet_24162004 saveWallet(Integer walletId,
                                               String walletName,
                                               String walletType,
                                               String balanceRaw,
                                               String accountRef,
                                               User_24162004 owner) {
        String cleanName = ValidationUtil_24162004.trim(walletName);
        if (ValidationUtil_24162004.isBlank(cleanName) || cleanName.length() > 100) {
            throw new IllegalArgumentException("Tên ví tài chính phải từ 1 đến 100 ký tự.");
        }

        String rawType = ValidationUtil_24162004.trimToNull(walletType);
        String resolvedType = rawType != null ? rawType.toUpperCase(Locale.ROOT) : "CASH";
        if (!ALLOWED_TYPES.contains(resolvedType)) {
            resolvedType = "CASH";
        }

        BigDecimal balance = ValidationUtil_24162004.parseMoney(balanceRaw, "Số dư ví", true);
        String cleanRef = ValidationUtil_24162004.trim(accountRef);
        if (cleanRef != null && cleanRef.length() > 50) {
            throw new IllegalArgumentException("Số tham chiếu tài khoản không quá 50 ký tự.");
        }

        FinancialWallet_24162004 target;
        if (walletId != null) {
            target = walletRepository.findByWalletIdAndUserUserId(walletId, owner.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ví cần cập nhật."));
        } else {
            target = new FinancialWallet_24162004();
            target.setUser(owner);
        }

        target.setWalletName(cleanName);
        target.setWalletType(resolvedType);
        target.setBalance(balance);
        target.setAccountRef(cleanRef != null ? cleanRef : "");

        return walletRepository.save(target);
    }

    @Override
    public void deleteWallet(Integer walletId, Integer userId) {
        FinancialWallet_24162004 existing = walletRepository.findByWalletIdAndUserUserId(walletId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ví cần xóa."));
        long linked = taskRepository.countByWalletWalletId(existing.getWalletId());
        if (linked > 0) {
            throw new IllegalArgumentException(
                    "Không thể xóa ví này vì đang có " + linked + " nhiệm vụ tài chính liên kết.");
        }
        walletRepository.delete(existing);
    }

    private void attachTaskCounts(Integer userId, List<FinancialWallet_24162004> wallets) {
        if (wallets.isEmpty() || userId == null) {
            return;
        }
        List<Object[]> rows = taskRepository.countTasksGroupedByWalletForUser(userId);
        Map<Integer, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            if (row[0] != null && row[1] != null) {
                map.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue());
            }
        }
        for (FinancialWallet_24162004 w : wallets) {
            w.setTaskCount(map.getOrDefault(w.getWalletId(), 0L));
        }
    }
}
