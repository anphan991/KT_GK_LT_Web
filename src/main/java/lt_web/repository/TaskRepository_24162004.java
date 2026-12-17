package lt_web.repository;

import lt_web.entity.Task_24162004;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TaskRepository_24162004 extends JpaRepository<Task_24162004, Integer> {

    @Query("SELECT t FROM Task_24162004 t "
            + "WHERE t.user.userId = :userId "
            + "AND (:startDate IS NULL OR t.dueDate >= :startDate) "
            + "AND (:endDate IS NULL OR t.dueDate <= :endDate) "
            + "ORDER BY t.dueDate ASC, t.taskId DESC")
    List<Task_24162004> findByUserAndDateRange(@Param("userId") Integer userId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM Task_24162004 t "
            + "WHERE t.user.userId = :userId "
            + "AND (:categoryId IS NULL OR t.category.categoryId = :categoryId) "
            + "AND (:status IS NULL OR UPPER(t.status) = UPPER(:status)) "
            + "AND (:flowType IS NULL OR UPPER(t.flowType) = UPPER(:flowType)) "
            + "AND (:kw IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(t.taskCode) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(COALESCE(t.evidenceNote, '')) LIKE LOWER(CONCAT('%', :kw, '%')))")
    Page<Task_24162004> searchUserTasksPaginated(@Param("userId") Integer userId,
                                                 @Param("categoryId") Integer categoryId,
                                                 @Param("status") String status,
                                                 @Param("flowType") String flowType,
                                                 @Param("kw") String keyword,
                                                 Pageable pageable);

    @Query("SELECT t FROM Task_24162004 t "
            + "WHERE t.user.userId = :userId "
            + "AND (:categoryId IS NULL OR t.category.categoryId = :categoryId) "
            + "AND (:status IS NULL OR UPPER(t.status) = UPPER(:status)) "
            + "AND (:flowType IS NULL OR UPPER(t.flowType) = UPPER(:flowType)) "
            + "AND (:kw IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(t.taskCode) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(COALESCE(t.evidenceNote, '')) LIKE LOWER(CONCAT('%', :kw, '%')))")
    List<Task_24162004> searchUserTasksFiltered(@Param("userId") Integer userId,
                                                @Param("categoryId") Integer categoryId,
                                                @Param("status") String status,
                                                @Param("flowType") String flowType,
                                                @Param("kw") String keyword,
                                                Sort sort);

    Optional<Task_24162004> findByTaskIdAndUserUserId(Integer taskId, Integer userId);

    List<Task_24162004> findByCategoryCategoryIdAndUserUserIdOrderByDueDateDesc(Integer categoryId, Integer userId);

    long countByCategoryCategoryId(Integer categoryId);

    long countByWalletWalletId(Integer walletId);

    Optional<Task_24162004> findByTaskCodeIgnoreCase(String taskCode);

    @Query("SELECT t.category.categoryId, COUNT(t), COALESCE(SUM(t.amount), 0) FROM Task_24162004 t "
            + "WHERE t.user.userId = :userId GROUP BY t.category.categoryId")
    List<Object[]> countAndSumTasksGroupedByCategoryForUser(@Param("userId") Integer userId);

    @Query("SELECT t.wallet.walletId, COUNT(t) FROM Task_24162004 t "
            + "WHERE t.user.userId = :userId AND t.wallet IS NOT NULL GROUP BY t.wallet.walletId")
    List<Object[]> countTasksGroupedByWalletForUser(@Param("userId") Integer userId);

    @Query("SELECT t FROM Task_24162004 t "
            + "WHERE (:userId IS NULL OR t.user.userId = :userId) "
            + "AND (:status IS NULL OR UPPER(t.status) = UPPER(:status)) "
            + "AND (:flowType IS NULL OR UPPER(t.flowType) = UPPER(:flowType)) "
            + "AND (:kw IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(t.taskCode) LIKE LOWER(CONCAT('%', :kw, '%')) "
            + "     OR LOWER(t.user.fullname) LIKE LOWER(CONCAT('%', :kw, '%'))) "
            + "ORDER BY t.dueDate DESC, t.taskId DESC")
    Page<Task_24162004> searchAllAdminTasks(@Param("userId") Integer userId,
                                            @Param("status") String status,
                                            @Param("flowType") String flowType,
                                            @Param("kw") String keyword,
                                            Pageable pageable);

    @Query("SELECT t.user.userId, COUNT(t), "
            + "COALESCE(SUM(CASE WHEN UPPER(t.flowType) = 'INCOME' THEN t.amount ELSE 0 END), 0), "
            + "COALESCE(SUM(CASE WHEN UPPER(t.flowType) = 'EXPENSE' THEN t.amount ELSE 0 END), 0) "
            + "FROM Task_24162004 t GROUP BY t.user.userId")
    List<Object[]> summarizeTasksByUser();

    List<Task_24162004> findByUserUserId(Integer userId);

    void deleteByUserUserId(Integer userId);
}
