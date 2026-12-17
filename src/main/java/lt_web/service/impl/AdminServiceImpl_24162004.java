package lt_web.service.impl;

import lt_web.entity.Category_24162004;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import lt_web.repository.CategoryRepository_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.repository.UserRepository_24162004;
import lt_web.service.AdminService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.EvidenceStorage_24162004;
import lt_web.util.PasswordUtil_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional
public class AdminServiceImpl_24162004 implements AdminService_24162004 {

    private final UserRepository_24162004 userRepository;
    private final FinancialWalletRepository_24162004 walletRepository;
    private final CategoryRepository_24162004 categoryRepository;
    private final TaskRepository_24162004 taskRepository;
    private final EvidenceStorage_24162004 evidenceStorage;

    public AdminServiceImpl_24162004(UserRepository_24162004 userRepository,
                                     FinancialWalletRepository_24162004 walletRepository,
                                     CategoryRepository_24162004 categoryRepository,
                                     TaskRepository_24162004 taskRepository,
                                     EvidenceStorage_24162004 evidenceStorage) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.categoryRepository = categoryRepository;
        this.taskRepository = taskRepository;
        this.evidenceStorage = evidenceStorage;
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalUsers() {
        return userRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userRepository.countByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public long countLockedUsers() {
        return Math.max(0L, userRepository.count() - userRepository.countByActiveTrue());
    }

    @Override
    @Transactional(readOnly = true)
    public long countAdminUsers() {
        return userRepository.countByRoleIgnoreCase(Constant_24162004.ROLE_ADMIN);
    }

    @Override
    @Transactional(readOnly = true)
    public long countSystemCategories() {
        return categoryRepository.countByUserIsNull();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveSystemCategories() {
        return categoryRepository.countByUserIsNullAndActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User_24162004> searchUsers(String keyword, String role, int page, int pageSize) {
        String cleanKw = ValidationUtil_24162004.trimToNull(keyword);
        String cleanRole = ValidationUtil_24162004.trimToNull(role);
        return userRepository.searchAdminUsers(
                cleanKw, cleanRole, PageRequest.of(Math.max(0, page - 1), pageSize));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User_24162004> findUserById(Integer userId) {
        if (userId == null) {
            return Optional.empty();
        }
        return userRepository.findById(userId);
    }

    @Override
    public User_24162004 saveAdminUser(Integer userId,
                                        String username,
                                        String fullname,
                                        String email,
                                        String phone,
                                        String role,
                                        boolean active,
                                        String rawPassword) {
        boolean editMode = userId != null;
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

        String resolvedRole = Constant_24162004.ROLE_ADMIN.equalsIgnoreCase(ValidationUtil_24162004.trim(role))
                ? Constant_24162004.ROLE_ADMIN
                : Constant_24162004.ROLE_USER;

        User_24162004 target;
        if (editMode) {
            target = userRepository.findById(userId)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản cần cập nhật."));
            Optional<User_24162004> emailOwner = userRepository.findByEmailIgnoreCase(cleanEmail);
            if (emailOwner.isPresent() && !emailOwner.get().getUserId().equals(userId)) {
                throw new IllegalArgumentException("Email đã được sử dụng bởi tài khoản khác.");
            }
            if (!ValidationUtil_24162004.isBlank(rawPassword)) {
                if (!ValidationUtil_24162004.isValidPassword(rawPassword)) {
                    throw new IllegalArgumentException("Mật khẩu mới phải từ 6 đến 50 ký tự.");
                }
                target.setPasswordHash(PasswordUtil_24162004.hashMd5(rawPassword));
            }
        } else {
            String cleanUsername = ValidationUtil_24162004.trim(username);
            if (!ValidationUtil_24162004.isValidUsername(cleanUsername)) {
                throw new IllegalArgumentException("Tên đăng nhập chỉ gồm chữ, số, dấu chấm hoặc gạch dưới (3-50 ký tự).");
            }
            if (!ValidationUtil_24162004.isValidPassword(rawPassword)) {
                throw new IllegalArgumentException("Mật khẩu phải từ 6 đến 50 ký tự.");
            }
            if (userRepository.existsByUsernameIgnoreCase(cleanUsername)) {
                throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
            }
            if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
                throw new IllegalArgumentException("Email đã tồn tại.");
            }
            target = new User_24162004();
            target.setUsername(cleanUsername);
            target.setPasswordHash(PasswordUtil_24162004.hashMd5(rawPassword));
            target.setMonthlyBudgetLimit(new BigDecimal("15000000.00"));
            target.setAvatar(Constant_24162004.DEFAULT_AVATAR_IMAGE);
            target.setCreatedAt(LocalDateTime.now());
        }

        target.setFullname(cleanFullname);
        target.setEmail(cleanEmail);
        target.setPhone(cleanPhone);
        target.setRole(resolvedRole.toUpperCase(Locale.ROOT));
        target.setActive(active);

        User_24162004 saved = userRepository.save(target);
        if (!editMode) {
            walletRepository.save(new FinancialWallet_24162004(
                    "Tiền mặt cá nhân", "CASH", new BigDecimal("2000000.00"), "Ví mặc định", saved));
            walletRepository.save(new FinancialWallet_24162004(
                    "Tài khoản ngân hàng", "BANK", new BigDecimal("5000000.00"), "Tài khoản chính", saved));
        }
        return saved;
    }

    @Override
    public User_24162004 toggleUserActive(Integer targetUserId, Integer currentAdminId) {
        if (targetUserId != null && targetUserId.equals(currentAdminId)) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản quản trị đang đăng nhập.");
        }
        User_24162004 user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản."));
        user.setActive(!user.isActive());
        return userRepository.save(user);
    }

    @Override
    public void deleteUser(Integer targetUserId, Integer currentAdminId) {
        if (targetUserId == null) {
            throw new IllegalArgumentException("Thiếu mã tài khoản cần xóa.");
        }
        if (targetUserId.equals(currentAdminId)) {
            throw new IllegalArgumentException("Không thể tự xóa tài khoản đang đăng nhập.");
        }
        User_24162004 user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản cần xóa."));

        List<Task_24162004> userTasks = taskRepository.findByUserUserId(targetUserId);
        for (Task_24162004 t : userTasks) {
            evidenceStorage.deleteUploadedEvidence(t.getEvidenceImage());
        }
        taskRepository.deleteByUserUserId(targetUserId);
        walletRepository.deleteByUserUserId(targetUserId);

        List<Category_24162004> ownedCategories = categoryRepository.findByUserUserId(targetUserId);
        for (Category_24162004 cat : ownedCategories) {
            if (taskRepository.countByCategoryCategoryId(cat.getCategoryId()) > 0) {
                cat.setUser(null);
                categoryRepository.save(cat);
            } else {
                categoryRepository.delete(cat);
            }
        }

        evidenceStorage.deleteUploadedEvidence(user.getAvatar());
        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Category_24162004> searchSystemCategories(String keyword, String flowType, int page, int pageSize) {
        String cleanKw = ValidationUtil_24162004.trimToNull(keyword);
        String cleanFlow = ValidationUtil_24162004.trimToNull(flowType);
        return categoryRepository.searchSystemDefaultsForAdmin(
                cleanKw, cleanFlow, PageRequest.of(Math.max(0, page - 1), pageSize));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Category_24162004> findSystemCategoryById(Integer categoryId) {
        if (categoryId == null) {
            return Optional.empty();
        }
        return categoryRepository.findByCategoryId(categoryId)
                .filter(c -> c.getUser() == null);
    }

    @Override
    public Category_24162004 saveSystemCategory(Integer categoryId,
                                                String categoryName,
                                                String categoryCode,
                                                String flowType,
                                                String iconColor,
                                                String description,
                                                boolean active) {
        String cleanName = ValidationUtil_24162004.trim(categoryName);
        if (ValidationUtil_24162004.isBlank(cleanName) || cleanName.length() > 120) {
            throw new IllegalArgumentException("Tên danh mục mặc định phải từ 1 đến 120 ký tự.");
        }

        String cleanCode = ValidationUtil_24162004.trimToNull(categoryCode);
        if (cleanCode == null) {
            cleanCode = "SYS-" + (System.currentTimeMillis() % 1000000L);
        } else {
            cleanCode = cleanCode.toUpperCase(Locale.ROOT);
            if (!ValidationUtil_24162004.isValidCode(cleanCode)) {
                throw new IllegalArgumentException("Mã danh mục chỉ gồm chữ, số, gạch ngang hoặc gạch dưới (2-60 ký tự).");
            }
        }

        String resolvedFlow = Constant_24162004.FLOW_INCOME.equalsIgnoreCase(ValidationUtil_24162004.trim(flowType))
                ? Constant_24162004.FLOW_INCOME
                : Constant_24162004.FLOW_EXPENSE;

        String cleanColor = ValidationUtil_24162004.trimToNull(iconColor);
        if (cleanColor == null) {
            cleanColor = Constant_24162004.FLOW_INCOME.equals(resolvedFlow) ? "#15803d" : "#1d4ed8";
        }
        String cleanDesc = ValidationUtil_24162004.trim(description);
        if (cleanDesc != null && cleanDesc.length() > 300) {
            throw new IllegalArgumentException("Mô tả danh mục không quá 300 ký tự.");
        }

        boolean editMode = categoryId != null;
        Category_24162004 target;
        if (editMode) {
            target = findSystemCategoryById(categoryId)
                    .orElseThrow(() -> new IllegalArgumentException("Chỉ có thể cập nhật danh mục mẫu dùng chung của hệ thống."));
        } else {
            target = new Category_24162004();
            target.setUser(null);
            target.setMonthlyQuota(BigDecimal.ZERO);
        }

        Optional<Category_24162004> existingByCode = categoryRepository.findByCategoryCodeIgnoreCase(cleanCode);
        if (existingByCode.isPresent() && (!editMode || !existingByCode.get().getCategoryId().equals(categoryId))) {
            throw new IllegalArgumentException("Mã danh mục \"" + cleanCode + "\" đã tồn tại.");
        }

        target.setCategoryName(cleanName);
        target.setCategoryCode(cleanCode);
        target.setFlowType(resolvedFlow);
        target.setIconColor(cleanColor);
        target.setDescription(cleanDesc != null ? cleanDesc : "");
        target.setActive(active);
        return categoryRepository.save(target);
    }

    @Override
    public Category_24162004 toggleSystemCategoryActive(Integer categoryId) {
        Category_24162004 cat = findSystemCategoryById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục mặc định của hệ thống."));
        cat.setActive(!cat.isActive());
        return categoryRepository.save(cat);
    }
}
