package lt_web.controller;

import jakarta.servlet.http.HttpSession;
import lt_web.entity.Category_24162004;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.Task_24162004;
import lt_web.entity.User_24162004;
import lt_web.service.CategoryService_24162004;
import lt_web.service.TaskService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tasks")
public class TaskController_24162004 {

    private final TaskService_24162004 taskService;
    private final CategoryService_24162004 categoryService;

    public TaskController_24162004(TaskService_24162004 taskService,
                                   CategoryService_24162004 categoryService) {
        this.taskService = taskService;
        this.categoryService = categoryService;
    }

    @GetMapping({"", "/"})
    public String list(@RequestParam(required = false) Integer categoryId,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String flowType,
                       @RequestParam(required = false) String q,
                       @RequestParam(required = false, defaultValue = "due_desc") String sort,
                       @RequestParam(required = false) Integer page,
                       HttpSession session,
                       Model model) {
        User_24162004 user = currentUser(session);
        int currentPage = ValidationUtil_24162004.parsePage(page);
        Page<Task_24162004> pageData = taskService.findPaginatedForUser(
                user.getUserId(), categoryId, status, flowType, q, sort,
                currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        int totalPages = Math.max(1, pageData.getTotalPages());
        if (currentPage > totalPages) {
            currentPage = totalPages;
            pageData = taskService.findPaginatedForUser(
                    user.getUserId(), categoryId, status, flowType, q, sort,
                    currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        }

        List<Task_24162004> allFiltered = taskService.findFilteredForUser(
                user.getUserId(), categoryId, status, flowType, q, sort);
        BigDecimal filteredIncome = BigDecimal.ZERO;
        BigDecimal filteredExpense = BigDecimal.ZERO;
        long filteredPendingCount = 0L;
        for (Task_24162004 t : allFiltered) {
            if (t.isIncome()) {
                filteredIncome = filteredIncome.add(t.getAmount());
            } else {
                filteredExpense = filteredExpense.add(t.getAmount());
            }
            if (!t.isCompleted()) {
                filteredPendingCount++;
            }
        }

        model.addAttribute("tasks", pageData.getContent());
        model.addAttribute("categories", categoryService.findAllVisibleForUser(user.getUserId()));
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedStatus", ValidationUtil_24162004.trimToNull(status));
        model.addAttribute("selectedFlowType", ValidationUtil_24162004.trimToNull(flowType));
        model.addAttribute("keyword", ValidationUtil_24162004.trimToNull(q));
        model.addAttribute("selectedSort", ValidationUtil_24162004.trimToNull(sort) != null ? sort : "due_desc");
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalTasks", pageData.getTotalElements());
        model.addAttribute("pageSize", Constant_24162004.CRUD_PAGE_SIZE);
        model.addAttribute("formattedFilteredIncome", ValidationUtil_24162004.formatVnd(filteredIncome));
        model.addAttribute("formattedFilteredExpense", ValidationUtil_24162004.formatVnd(filteredExpense));
        model.addAttribute("filteredPendingCount", filteredPendingCount);
        model.addAttribute("activeNav", "tasks");
        model.addAttribute("pageTitle", "Quản lý nhiệm vụ tài chính | MyLedger");
        return "tasks/list";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(required = false) Integer categoryId,
                                            @RequestParam(required = false) String status,
                                            @RequestParam(required = false) String flowType,
                                            @RequestParam(required = false) String q,
                                            @RequestParam(required = false, defaultValue = "due_desc") String sort,
                                            HttpSession session) {
        User_24162004 user = currentUser(session);
        List<Task_24162004> rows = taskService.findFilteredForUser(
                user.getUserId(), categoryId, status, flowType, q, sort);

        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("Ma nhiem vu,Tieu de,Danh muc,Nguon tien,Dong tien,So tien VND,Han thuc hien,Ngay thuc te,Trang thai,Uu tien,Minh chung\n");
        for (Task_24162004 t : rows) {
            sb.append(csvCell(t.getTaskCode())).append(',')
                    .append(csvCell(t.getTitle())).append(',')
                    .append(csvCell(t.getCategoryName())).append(',')
                    .append(csvCell(t.getWalletName())).append(',')
                    .append(csvCell(t.getFlowLabel())).append(',')
                    .append(t.getAmount().toPlainString()).append(',')
                    .append(t.getDueDate() != null ? t.getDueDate().toString() : "").append(',')
                    .append(t.getTransactionDate() != null ? t.getTransactionDate().toString() : "").append(',')
                    .append(csvCell(t.getStatusLabel())).append(',')
                    .append(csvCell(t.getPriorityLabel())).append(',')
                    .append(csvCell(t.getSafeEvidencePath())).append('\n');
        }

        byte[] csvBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"myledger_tasks.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csvBytes);
    }

    @GetMapping("/new")
    public String newForm(HttpSession session, Model model) {
        User_24162004 user = currentUser(session);
        Task_24162004 blank = new Task_24162004();
        blank.setFlowType(Constant_24162004.FLOW_EXPENSE);
        blank.setStatus(Constant_24162004.STATUS_PENDING);
        blank.setPriority(Constant_24162004.PRIORITY_MEDIUM);
        blank.setDueDate(LocalDate.now());
        blank.setAmount(new BigDecimal("500000"));
        blank.setEvidenceImage(Constant_24162004.DEFAULT_EVIDENCE_IMAGE);

        populateFormModel(model, user, blank, false);
        return "tasks/form";
    }

    @GetMapping("/detail")
    public String detail(@RequestParam(required = false) Integer id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        User_24162004 user = currentUser(session);
        Optional<Task_24162004> opt = taskService.findByIdForUser(id, user.getUserId());
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy nhiệm vụ tài chính yêu cầu.");
            return "redirect:/tasks";
        }
        model.addAttribute("task", opt.get());
        model.addAttribute("activeNav", "tasks");
        model.addAttribute("pageTitle", "Chi tiết nhiệm vụ | MyLedger");
        return "tasks/detail";
    }

    @PostMapping("/upload-evidence")
    public String uploadEvidence(@RequestParam Integer id,
                                 @RequestParam(value = "evidenceFile", required = false) MultipartFile evidenceFile,
                                 @RequestParam(required = false) String evidenceNote,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        User_24162004 user = currentUser(session);
        try {
            Task_24162004 updated = taskService.uploadEvidenceForTask(id, evidenceFile, evidenceNote, user);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã lưu hình minh chứng mới tại thư mục web: " + updated.getEvidenceImage());
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/tasks/detail?id=" + id;
    }

    @PostMapping("/toggle-status")
    public String toggleStatus(@RequestParam Integer id,
                               @RequestParam(required = false) String backTo,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        User_24162004 user = currentUser(session);
        try {
            Task_24162004 updated = taskService.toggleTaskStatus(id, user.getUserId());
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã chuyển nhiệm vụ \"" + updated.getTitle() + "\" sang trạng thái " + updated.getStatusLabel() + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        if ("detail".equalsIgnoreCase(backTo)) {
            return "redirect:/tasks/detail?id=" + id;
        }
        return "redirect:/tasks";
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam(required = false) Integer id,
                           HttpSession session,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        User_24162004 user = currentUser(session);
        Optional<Task_24162004> opt = taskService.findByIdForUser(id, user.getUserId());
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy nhiệm vụ cần chỉnh sửa.");
            return "redirect:/tasks";
        }
        populateFormModel(model, user, opt.get(), true);
        return "tasks/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer taskId,
                       @RequestParam(required = false) String taskCode,
                       @RequestParam(required = false) String title,
                       @RequestParam(required = false) Integer categoryId,
                       @RequestParam(required = false) Integer walletId,
                       @RequestParam(required = false) String amount,
                       @RequestParam(required = false) String flowType,
                       @RequestParam(required = false) String dueDate,
                       @RequestParam(required = false) String transactionDate,
                       @RequestParam(required = false) String status,
                       @RequestParam(required = false) String priority,
                       @RequestParam(required = false) String evidenceNote,
                       @RequestParam(required = false) String description,
                       @RequestParam(required = false) String existingEvidence,
                       @RequestParam(value = "evidenceFile", required = false) MultipartFile evidenceFile,
                       HttpSession session,
                       RedirectAttributes redirectAttributes,
                       Model model) {
        User_24162004 user = currentUser(session);
        try {
            Task_24162004 saved = taskService.saveTask(
                    taskId, taskCode, title, categoryId, walletId, amount, flowType,
                    dueDate, transactionDate, status, priority, evidenceNote, description,
                    existingEvidence, evidenceFile, user);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    taskId != null
                            ? "Đã cập nhật nhiệm vụ \"" + saved.getTitle() + "\"."
                            : "Đã tạo nhiệm vụ mới \"" + saved.getTitle() + "\".");
            return "redirect:/tasks";
        } catch (IllegalArgumentException ex) {
            Task_24162004 formState = new Task_24162004();
            formState.setTaskId(taskId);
            formState.setTaskCode(ValidationUtil_24162004.trim(taskCode));
            formState.setTitle(ValidationUtil_24162004.trim(title));
            formState.setFlowType(ValidationUtil_24162004.trimToNull(flowType) != null ? flowType : "EXPENSE");
            formState.setStatus(ValidationUtil_24162004.trimToNull(status) != null ? status : "PENDING");
            formState.setPriority(ValidationUtil_24162004.trimToNull(priority) != null ? priority : "MEDIUM");
            formState.setDueDate(ValidationUtil_24162004.parseOptionalDate(dueDate));
            formState.setTransactionDate(ValidationUtil_24162004.parseOptionalDate(transactionDate));
            formState.setEvidenceNote(ValidationUtil_24162004.trim(evidenceNote));
            formState.setDescription(ValidationUtil_24162004.trim(description));
            formState.setEvidenceImage(ValidationUtil_24162004.trimToNull(existingEvidence) != null
                    ? existingEvidence
                    : Constant_24162004.DEFAULT_EVIDENCE_IMAGE);
            try {
                formState.setAmount(ValidationUtil_24162004.parseMoney(amount, "Số tiền", true));
            } catch (IllegalArgumentException ignored) {
                formState.setAmount(BigDecimal.ZERO);
            }
            if (categoryId != null) {
                Category_24162004 c = new Category_24162004();
                c.setCategoryId(categoryId);
                formState.setCategory(c);
            }
            if (walletId != null) {
                FinancialWallet_24162004 w = new FinancialWallet_24162004();
                w.setWalletId(walletId);
                formState.setWallet(w);
            }

            model.addAttribute("errorMessage", ex.getMessage());
            populateFormModel(model, user, formState, taskId != null);
            return "tasks/form";
        }
    }

    @GetMapping("/delete")
    public String deleteConfirm(@RequestParam(required = false) Integer id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User_24162004 user = currentUser(session);
        Optional<Task_24162004> opt = taskService.findByIdForUser(id, user.getUserId());
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy nhiệm vụ cần xóa.");
            return "redirect:/tasks";
        }
        model.addAttribute("task", opt.get());
        model.addAttribute("activeNav", "tasks");
        model.addAttribute("pageTitle", "Xác nhận xóa nhiệm vụ | MyLedger");
        return "tasks/delete";
    }

    @PostMapping("/delete")
    public String deleteExecute(@RequestParam Integer id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User_24162004 user = currentUser(session);
        try {
            taskService.deleteTask(id, user.getUserId());
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã xóa nhiệm vụ tài chính #" + id + " khỏi hệ thống.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/tasks";
    }

    private void populateFormModel(Model model, User_24162004 user, Task_24162004 taskForm, boolean editMode) {
        model.addAttribute("taskForm", taskForm);
        model.addAttribute("editMode", editMode);
        model.addAttribute("categories", categoryService.findAllVisibleForUser(user.getUserId()));
        model.addAttribute("wallets", taskService.findWalletsForUser(user.getUserId()));
        model.addAttribute("activeNav", "tasks");
        model.addAttribute("pageTitle", editMode ? "Cập nhật nhiệm vụ tài chính | MyLedger" : "Thêm nhiệm vụ mới | MyLedger");
    }

    private String csvCell(String raw) {
        if (raw == null) {
            return "\"\"";
        }
        String escaped = raw.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ");
        return "\"" + escaped + "\"";
    }

    private User_24162004 currentUser(HttpSession session) {
        return (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
    }
}
