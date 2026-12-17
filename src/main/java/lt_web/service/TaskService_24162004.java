package lt_web.service;

import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface TaskService_24162004 {

    default Page<Task_24162004> findPaginatedForUser(Integer userId,
                                                     Integer categoryId,
                                                     String status,
                                                     String flowType,
                                                     String keyword,
                                                     int page,
                                                     int pageSize) {
        return findPaginatedForUser(userId, categoryId, status, flowType, keyword, "due_desc", page, pageSize);
    }

    Page<Task_24162004> findPaginatedForUser(Integer userId,
                                             Integer categoryId,
                                             String status,
                                             String flowType,
                                             String keyword,
                                             String sortKey,
                                             int page,
                                             int pageSize);

    List<Task_24162004> findFilteredForUser(Integer userId,
                                            Integer categoryId,
                                            String status,
                                            String flowType,
                                            String keyword,
                                            String sortKey);

    Optional<Task_24162004> findByIdForUser(Integer taskId, Integer userId);

    List<Task_24162004> findByCategoryAndUser(Integer categoryId, Integer userId);

    List<FinancialWallet_24162004> findWalletsForUser(Integer userId);

    Task_24162004 saveTask(Integer taskId,
                           String taskCode,
                           String title,
                           Integer categoryId,
                           Integer walletId,
                           String amountRaw,
                           String flowType,
                           String dueDateRaw,
                           String transactionDateRaw,
                           String status,
                           String priority,
                           String evidenceNote,
                           String description,
                           String existingEvidence,
                           MultipartFile evidenceFile,
                           User_24162004 owner);

    Task_24162004 uploadEvidenceForTask(Integer taskId,
                                        MultipartFile evidenceFile,
                                        String evidenceNote,
                                        User_24162004 owner);

    Task_24162004 toggleTaskStatus(Integer taskId, Integer userId);

    void deleteTask(Integer taskId, Integer userId);
}
