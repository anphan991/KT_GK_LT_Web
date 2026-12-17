package lt_web.repository;

import lt_web.entity.Category_24162004;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository_24162004 extends JpaRepository<Category_24162004, Integer> {

    @Query("SELECT c FROM Category_24162004 c WHERE (c.user IS NULL OR c.user.userId = :userId) ORDER BY c.categoryId ASC")
    List<Category_24162004> findAllVisibleForUser(@Param("userId") Integer userId);

    @Query("SELECT c FROM Category_24162004 c "
            + "WHERE (c.user IS NULL OR c.user.userId = :userId) "
            + "AND (:flowType IS NULL OR UPPER(c.flowType) = UPPER(:flowType)) "
            + "AND (:activeOnly IS NULL OR c.active = :activeOnly) "
            + "AND (:kw IS NULL OR LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(c.categoryCode) LIKE LOWER(CONCAT('%', :kw, '%'))) "
            + "ORDER BY c.categoryId ASC")
    Page<Category_24162004> searchVisiblePaginated(@Param("userId") Integer userId,
                                                   @Param("kw") String keyword,
                                                   @Param("flowType") String flowType,
                                                   @Param("activeOnly") Boolean activeOnly,
                                                   Pageable pageable);

    @Query("SELECT c FROM Category_24162004 c "
            + "WHERE c.user IS NULL "
            + "AND (:flowType IS NULL OR UPPER(c.flowType) = UPPER(:flowType)) "
            + "AND (:kw IS NULL OR LOWER(c.categoryName) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(c.categoryCode) LIKE LOWER(CONCAT('%', :kw, '%'))) "
            + "ORDER BY c.categoryId ASC")
    Page<Category_24162004> searchSystemDefaultsForAdmin(@Param("kw") String keyword,
                                                           @Param("flowType") String flowType,
                                                           Pageable pageable);

    long countByUserIsNull();

    long countByUserIsNullAndActiveTrue();

    List<Category_24162004> findByUserUserId(Integer userId);

    Optional<Category_24162004> findByCategoryCodeIgnoreCase(String categoryCode);

    Optional<Category_24162004> findByCategoryId(Integer categoryId);
}
