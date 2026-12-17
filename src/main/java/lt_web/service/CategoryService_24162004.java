package lt_web.service;

import lt_web.entity.Category_24162004;
import lt_web.entity.User_24162004;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface CategoryService_24162004 {

    List<Category_24162004> findAllVisibleForUser(Integer userId);

    default Page<Category_24162004> findPaginatedForUser(Integer userId, String keyword, String flowType,
                                                         int page, int pageSize) {
        return findPaginatedForUser(userId, keyword, flowType, null, page, pageSize);
    }

    Page<Category_24162004> findPaginatedForUser(Integer userId, String keyword, String flowType,
                                                 Boolean activeOnly, int page, int pageSize);

    Optional<Category_24162004> findByIdVisible(Integer categoryId, Integer userId);

    Category_24162004 saveCategory(Integer categoryId,
                                   String categoryName,
                                   String categoryCode,
                                   String flowType,
                                   String monthlyQuotaRaw,
                                   String iconColor,
                                   String description,
                                   boolean active,
                                   User_24162004 owner);

    void deleteCategory(Integer categoryId, Integer userId);
}
