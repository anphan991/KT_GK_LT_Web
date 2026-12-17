package lt_web.service.impl;

import lt_web.entity.Category_24162004;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import lt_web.repository.CategoryRepository_24162004;
import lt_web.repository.FinancialWalletRepository_24162004;
import lt_web.repository.TaskRepository_24162004;
import lt_web.service.TaskService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.EvidenceStorage_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
@Transactional
public class TaskServiceImpl_24162004 implements TaskService_24162004 {

    private final TaskRepository_24162004 taskRepository;
    private final CategoryRepository_24162004 categoryRepository;
    private final FinancialWalletRepository_24162004 walletRepository;
    private final EvidenceStorage_24162004 evidenceStorage;

    public TaskServiceImpl_24162004(TaskRepository_24162004 taskRepository,
                                    CategoryRepository_24162004 categoryRepository,
                                    FinancialWalletRepository_24162004 walletRepository,
                                    EvidenceStorage_24162004 evidenceStorage) {
        this.taskRepository = taskRepository;
        this.categoryRepository = categoryRepository;
        this.walletRepository = walletRepository;
        this.evidenceStorage = evidenceStorage;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Task_24162004> findPaginatedForUser(Integer userId,
                                                    Integer categoryId,
                                                    String status,
                                                    String flowType,
                                                    String keyword,
                                                    String sortKey,
                                                    int page,
                                                    int pageSize) {
        String cleanKw = ValidationUtil_24162004.trimToNull(keyword);
        String cleanStatus = ValidationUtil_24162004.trimToNull(status);
        String cleanFlow = ValidationUtil_24162004.trimToNull(flowType);
        return taskRepository.searchUserTasksPaginated(
                userId, categoryId, cleanStatus, cleanFlow, cleanKw,
                PageRequest.of(Math.max(0, page - 1), pageSize, resolveSort(sortKey)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task_24162004> findFilteredForUser(Integer userId,
                                                   Integer categoryId,
                                                   String status,
                                                   String flowType,
                                                   String keyword,
                                                   String sortKey) {
        String cleanKw = ValidationUtil_24162004.trimToNull(keyword);
        String cleanStatus = ValidationUtil_24162004.trimToNull(status);
        String cleanFlow = ValidationUtil_24162004.trimToNull(flowType);
        return taskRepository.searchUserTasksFiltered(
                userId, categoryId, cleanStatus, cleanFlow, cleanKw, resolveSort(sortKey));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Task_24162004> findByIdForUser(Integer taskId, Integer userId) {
        if (taskId == null || userId == null) {
            return Optional.empty();
        }
        return taskRepository.findByTaskIdAndUserUserId(taskId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task_24162004> findByCategoryAndUser(Integer categoryId, Integer userId) {
        if (categoryId == null || userId == null) {
            return List.of();
        }
        return taskRepository.findByCategoryCategoryIdAndUserUserIdOrderByDueDateDesc(categoryId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FinancialWallet_24162004> findWalletsForUser(Integer userId) {
        return walletRepository.findByUserUserIdOrderByWalletIdAsc(userId);
    }

    @Override
    public Task_24162004 saveTask(Integer taskId,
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
                                  User_24162004 owner) {
        String cleanTitle = ValidationUtil_24162004.trim(title);
        if (ValidationUtil_24162004.isBlank(cleanTitle) || cleanTitle.length() > 200) {
            throw new IllegalArgumentException("Tiêu đề nhiệm vụ phải từ 1 đến 200 ký tự.");
        }

        String cleanCode = ValidationUtil_24162004.trimToNull(taskCode);
        if (cleanCode == null) {
            cleanCode = "FIN-2026-" + (100 + (System.currentTimeMillis() % 899));
        } else {
            cleanCode = cleanCode.toUpperCase(Locale.ROOT);
            if (!ValidationUtil_24162004.isValidCode(cleanCode)) {
                throw new IllegalArgumentException("Mã nhiệm vụ chỉ gồm chữ, số, gạch ngang hoặc gạch dưới.");
            }
        }

        BigDecimal amount = ValidationUtil_24162004.parseMoney(amountRaw, "Số tiền nhiệm vụ", false);
        LocalDate dueDate = ValidationUtil_24162004.parseOptionalDate(dueDateRaw);
        if (dueDate == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày dự kiến thực hiện hợp lệ.");
        }
        LocalDate transactionDate = ValidationUtil_24162004.parseOptionalDate(transactionDateRaw);

        if (categoryId == null) {
            throw new IllegalArgumentException("Vui lòng chọn danh mục cho nhiệm vụ.");
        }
        Category_24162004 category = categoryRepository.findByCategoryId(categoryId)
                .filter(c -> c.getUser() == null || c.getUser().getUserId().equals(owner.getUserId()))
                .orElseThrow(() -> new IllegalArgumentException("Danh mục đã chọn không hợp lệ."));

        FinancialWallet_24162004 wallet = null;
        if (walletId != null) {
            wallet = walletRepository.findByWalletIdAndUserUserId(walletId, owner.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Ví tài chính đã chọn không hợp lệ."));
        }

        String resolvedFlow = Constant_24162004.FLOW_INCOME.equalsIgnoreCase(ValidationUtil_24162004.trim(flowType))
                ? Constant_24162004.FLOW_INCOME
                : Constant_24162004.FLOW_EXPENSE;

        String resolvedStatus = resolveStatus(status);
        String resolvedPriority = resolvePriority(priority);

        String cleanEvidenceNote = ValidationUtil_24162004.trim(evidenceNote);
        if (cleanEvidenceNote != null && cleanEvidenceNote.length() > 250) {
            throw new IllegalArgumentException("Ghi chú minh chứng không quá 250 ký tự.");
        }
        String cleanDesc = ValidationUtil_24162004.trim(description);
        if (cleanDesc != null && cleanDesc.length() > 500) {
            throw new IllegalArgumentException("Mô tả nhiệm vụ không quá 500 ký tự.");
        }

        boolean editMode = taskId != null;
        Task_24162004 target;
        String oldEvidence = null;

        if (editMode) {
            target = findByIdForUser(taskId, owner.getUserId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhiệm vụ cần cập nhật."));
            oldEvidence = target.getEvidenceImage();
        } else {
            target = new Task_24162004();
            target.setUser(owner);
        }

        Optional<Task_24162004> codeOwner = taskRepository.findByTaskCodeIgnoreCase(cleanCode);
        if (codeOwner.isPresent() && (!editMode || !codeOwner.get().getTaskId().equals(taskId))) {
            throw new IllegalArgumentException("Mã nhiệm vụ \"" + cleanCode + "\" đã tồn tại.");
        }

        String resolvedEvidence = ValidationUtil_24162004.trimToNull(existingEvidence);
        if (resolvedEvidence == null && editMode) {
            resolvedEvidence = oldEvidence;
        }
        if (evidenceFile != null && !evidenceFile.isEmpty()) {
            resolvedEvidence = evidenceStorage.saveEvidenceImage(evidenceFile);
        }
        if (ValidationUtil_24162004.isBlank(resolvedEvidence)) {
            resolvedEvidence = Constant_24162004.DEFAULT_EVIDENCE_IMAGE;
        }

        if (Constant_24162004.STATUS_COMPLETED.equals(resolvedStatus) && transactionDate == null) {
            transactionDate = LocalDate.now();
        }

        target.setTaskCode(cleanCode);
        target.setTitle(cleanTitle);
        target.setCategory(category);
        target.setWallet(wallet);
        target.setAmount(amount);
        target.setFlowType(resolvedFlow);
        target.setDueDate(dueDate);
        target.setTransactionDate(transactionDate);
        target.setStatus(resolvedStatus);
        target.setPriority(resolvedPriority);
        target.setEvidenceNote(cleanEvidenceNote != null ? cleanEvidenceNote : "");
        target.setDescription(cleanDesc != null ? cleanDesc : "");
        target.setEvidenceImage(resolvedEvidence);

        Task_24162004 saved = taskRepository.save(target);
        if (editMode && oldEvidence != null && !oldEvidence.equals(resolvedEvidence)) {
            evidenceStorage.deleteUploadedEvidence(oldEvidence);
        }
        return saved;
    }

    @Override
    public Task_24162004 uploadEvidenceForTask(Integer taskId,
                                               MultipartFile evidenceFile,
                                               String evidenceNote,
                                               User_24162004 owner) {
        Task_24162004 task = findByIdForUser(taskId, owner.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhiệm vụ."));
        if (evidenceFile == null || evidenceFile.isEmpty()) {
            throw new IllegalArgumentException("Vui lòng chọn tệp ảnh biên lai hoặc chứng từ để tải lên.");
        }
        String newPath = evidenceStorage.saveEvidenceImage(evidenceFile);
        String oldPath = task.getEvidenceImage();
        task.setEvidenceImage(newPath);

        String cleanNote = ValidationUtil_24162004.trimToNull(evidenceNote);
        if (cleanNote != null) {
            task.setEvidenceNote(cleanNote.length() > 250 ? cleanNote.substring(0, 250) : cleanNote);
        }

        Task_24162004 saved = taskRepository.save(task);
        if (oldPath != null && !oldPath.equals(newPath)) {
            evidenceStorage.deleteUploadedEvidence(oldPath);
        }
        return saved;
    }

    @Override
    public Task_24162004 toggleTaskStatus(Integer taskId, Integer userId) {
        Task_24162004 task = findByIdForUser(taskId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhiệm vụ cần cập nhật trạng thái."));
        if (Constant_24162004.STATUS_COMPLETED.equalsIgnoreCase(task.getStatus())) {
            task.setStatus(Constant_24162004.STATUS_PENDING);
        } else {
            task.setStatus(Constant_24162004.STATUS_COMPLETED);
            if (task.getTransactionDate() == null) {
                task.setTransactionDate(LocalDate.now());
            }
        }
        return taskRepository.save(task);
    }

    @Override
    public void deleteTask(Integer taskId, Integer userId) {
        Task_24162004 existing = findByIdForUser(taskId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nhiệm vụ cần xóa."));
        String oldEvidence = existing.getEvidenceImage();
        taskRepository.delete(existing);
        evidenceStorage.deleteUploadedEvidence(oldEvidence);
    }

    private Sort resolveSort(String sortKey) {
        if ("due_asc".equalsIgnoreCase(sortKey)) {
            return Sort.by(Sort.Order.asc("dueDate"), Sort.Order.desc("taskId"));
        }
        if ("amount_desc".equalsIgnoreCase(sortKey)) {
            return Sort.by(Sort.Order.desc("amount"), Sort.Order.desc("taskId"));
        }
        if ("amount_asc".equalsIgnoreCase(sortKey)) {
            return Sort.by(Sort.Order.asc("amount"), Sort.Order.desc("taskId"));
        }
        return Sort.by(Sort.Order.desc("dueDate"), Sort.Order.desc("taskId"));
    }

    private String resolveStatus(String status) {
        String s = ValidationUtil_24162004.trim(status);
        if (Constant_24162004.STATUS_COMPLETED.equalsIgnoreCase(s)) {
            return Constant_24162004.STATUS_COMPLETED;
        }
        if (Constant_24162004.STATUS_OVERDUE.equalsIgnoreCase(s)) {
            return Constant_24162004.STATUS_OVERDUE;
        }
        return Constant_24162004.STATUS_PENDING;
    }

    private String resolvePriority(String priority) {
        String p = ValidationUtil_24162004.trim(priority);
        if (Constant_24162004.PRIORITY_HIGH.equalsIgnoreCase(p)) {
            return Constant_24162004.PRIORITY_HIGH;
        }
        if (Constant_24162004.PRIORITY_LOW.equalsIgnoreCase(p)) {
            return Constant_24162004.PRIORITY_LOW;
        }
        return Constant_24162004.PRIORITY_MEDIUM;
    }
}
