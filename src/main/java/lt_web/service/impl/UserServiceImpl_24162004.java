package lt_web.service.impl;

import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.User_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.UserRepository_24162004;
import lt_web.service.UserService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.EvidenceStorage_24162004;
import lt_web.util.PasswordUtil_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional
public class UserServiceImpl_24162004 implements UserService_24162004 {

    private final UserRepository_24162004 userRepository;
    private final FinancialWalletRepository_24162004 walletRepository;
    private final EvidenceStorage_24162004 evidenceStorage;

    public UserServiceImpl_24162004(UserRepository_24162004 userRepository,
                                    FinancialWalletRepository_24162004 walletRepository,
                                    EvidenceStorage_24162004 evidenceStorage) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.evidenceStorage = evidenceStorage;
    }

    @Override
    @Transactional(readOnly = true)
    public User_24162004 authenticate(String usernameOrEmail, String rawPassword) {
        String identifier = ValidationUtil_24162004.trim(usernameOrEmail);
        if (ValidationUtil_24162004.isBlank(identifier) || ValidationUtil_24162004.isBlank(rawPassword)) {
            throw new IllegalArgumentException("Vui lòng nhập tên đăng nhập và mật khẩu.");
        }

        Optional<User_24162004> userOpt = userRepository.findByUsernameIgnoreCase(identifier);
        if (userOpt.isEmpty() && identifier.contains("@")) {
            userOpt = userRepository.findByEmailIgnoreCase(identifier);
        }

        User_24162004 user = userOpt.orElseThrow(
                () -> new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác."));

        if (!PasswordUtil_24162004.matches(rawPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không chính xác.");
        }
        if (!user.isActive()) {
            throw new IllegalArgumentException("Tài khoản đang bị tạm khóa.");
        }
        return user;
    }

    @Override
    public User_24162004 registerUser(String username,
                                      String email,
                                      String fullname,
                                      String phone,
                                      String monthlyBudgetRaw,
                                      String password,
                                      String confirmPassword) {
        String cleanUsername = ValidationUtil_24162004.trim(username);
        String cleanEmail = ValidationUtil_24162004.trim(email);
        String cleanFullname = ValidationUtil_24162004.trim(fullname);
        String cleanPhone = ValidationUtil_24162004.trimToNull(phone);

        if (!ValidationUtil_24162004.isValidUsername(cleanUsername)) {
            throw new IllegalArgumentException("Username chỉ gồm chữ, số, dấu chấm hoặc gạch dưới (3-50 ký tự).");
        }
        if (!ValidationUtil_24162004.isValidFullname(cleanFullname)) {
            throw new IllegalArgumentException("Họ và tên phải từ 2 đến 100 ký tự.");
        }
        if (!ValidationUtil_24162004.isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (!ValidationUtil_24162004.isValidPhone(cleanPhone)) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }
        if (!ValidationUtil_24162004.isValidPassword(password)) {
            throw new IllegalArgumentException("Mật khẩu phải từ 6 đến 50 ký tự.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Mật khẩu xác nhận không khớp.");
        }
        if (userRepository.existsByUsernameIgnoreCase(cleanUsername)) {
            throw new IllegalArgumentException("Username đã tồn tại trong hệ thống.");
        }
        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("Email đã được đăng ký bởi tài khoản khác.");
        }

        BigDecimal budgetLimit = ValidationUtil_24162004.isBlank(monthlyBudgetRaw)
                ? new BigDecimal("15000000.00")
                : ValidationUtil_24162004.parseMoney(monthlyBudgetRaw, "Hạn mức chi tiêu tháng", false);

        User_24162004 user = new User_24162004();
        user.setUsername(cleanUsername);
        user.setPasswordHash(PasswordUtil_24162004.hashMd5(password));
        user.setFullname(cleanFullname);
        user.setEmail(cleanEmail);
        user.setPhone(cleanPhone);
        user.setMonthlyBudgetLimit(budgetLimit);
        user.setAvatar(Constant_24162004.DEFAULT_AVATAR_IMAGE);
        user.setRole("USER");
        user.setActive(true);
        user.setCreatedAt(LocalDateTime.now());

        User_24162004 saved = userRepository.save(user);

        walletRepository.save(new FinancialWallet_24162004(
                "Tiền mặt cá nhân", "CASH", new BigDecimal("2000000.00"), "Ví mặc định", saved));
        walletRepository.save(new FinancialWallet_24162004(
                "Tài khoản Ngân hàng", "BANK", new BigDecimal("5000000.00"), "Tài khoản chính", saved));

        return saved;
    }

    @Override
    public User_24162004 updateProfile(Integer userId,
                                       String fullname,
                                       String email,
                                       String phone,
                                       String monthlyBudgetRaw,
                                       String newPassword,
                                       MultipartFile avatarFile) {
        User_24162004 user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hồ sơ người dùng."));

        String cleanFullname = ValidationUtil_24162004.trim(fullname);
        String cleanEmail = ValidationUtil_24162004.trim(email);
        String cleanPhone = ValidationUtil_24162004.trimToNull(phone);

        if (!ValidationUtil_24162004.isValidFullname(cleanFullname)) {
            throw new IllegalArgumentException("Họ và tên phải từ 2 đến 100 ký tự.");
        }
        if (!ValidationUtil_24162004.isValidEmail(cleanEmail)) {
            throw new IllegalArgumentException("Email không hợp lệ.");
        }
        if (!ValidationUtil_24162004.isValidPhone(cleanPhone)) {
            throw new IllegalArgumentException("Số điện thoại không hợp lệ.");
        }

        Optional<User_24162004> emailOwner = userRepository.findByEmailIgnoreCase(cleanEmail);
        if (emailOwner.isPresent() && !emailOwner.get().getUserId().equals(userId)) {
            throw new IllegalArgumentException("Email này đang thuộc về tài khoản khác.");
        }

        BigDecimal budgetLimit = ValidationUtil_24162004.parseMoney(monthlyBudgetRaw, "Hạn mức chi tiêu tháng", false);
        user.setFullname(cleanFullname);
        user.setEmail(cleanEmail);
        user.setPhone(cleanPhone);
        user.setMonthlyBudgetLimit(budgetLimit);

        if (!ValidationUtil_24162004.isBlank(newPassword)) {
            if (!ValidationUtil_24162004.isValidPassword(newPassword)) {
                throw new IllegalArgumentException("Mật khẩu mới phải từ 6 đến 50 ký tự.");
            }
            user.setPasswordHash(PasswordUtil_24162004.hashMd5(newPassword));
        }

        if (avatarFile != null && !avatarFile.isEmpty()) {
            String newAvatar = evidenceStorage.saveAvatarImage(avatarFile);
            String oldAvatar = user.getAvatar();
            user.setAvatar(newAvatar);
            evidenceStorage.deleteUploadedEvidence(oldAvatar);
        }

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User_24162004> findById(Integer userId) {
        return userRepository.findById(userId);
    }
}
