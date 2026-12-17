package lt_web.service;

import lt_web.entity.Category_24162004;
import lt_web.entity.User_24162004;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface AdminService_24162004 {

    long countTotalUsers();

    long countActiveUsers();

    long countLockedUsers();

    long countAdminUsers();

    long countSystemCategories();

    long countActiveSystemCategories();

    Page<User_24162004> searchUsers(String keyword, String role, int page, int pageSize);

    Optional<User_24162004> findUserById(Integer userId);

    User_24162004 saveAdminUser(Integer userId,
                                String username,
                                String fullname,
                                String email,
                                String phone,
                                String role,
                                boolean active,
                                String rawPassword);

    User_24162004 toggleUserActive(Integer targetUserId, Integer currentAdminId);

    void deleteUser(Integer targetUserId, Integer currentAdminId);

    Page<Category_24162004> searchSystemCategories(String keyword, String flowType, int page, int pageSize);

    Optional<Category_24162004> findSystemCategoryById(Integer categoryId);

    Category_24162004 saveSystemCategory(Integer categoryId,
                                         String categoryName,
                                         String categoryCode,
                                         String flowType,
                                         String iconColor,
                                         String description,
                                         boolean active);

    Category_24162004 toggleSystemCategoryActive(Integer categoryId);
}
