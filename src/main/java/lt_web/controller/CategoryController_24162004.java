package lt_web.controller;

import jakarta.servlet.http.HttpSession;
import lt_web.entity.Category_24162004;
import lt_web.entity.User_24162004;
import lt_web.service.CategoryService_24162004;
import lt_web.service.TaskService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Optional;

@Controller
@RequestMapping("/categories")
public class CategoryController_24162004 {

    private final CategoryService_24162004 categoryService;
    private final TaskService_24162004 taskService;

    public CategoryController_24162004(CategoryService_24162004 categoryService,
                                       TaskService_24162004 taskService) {
        this.categoryService = categoryService;
        this.taskService = taskService;
    }

    @GetMapping({"", "/"})
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) String flowType,
                       @RequestParam(required = false) String activeFilter,
                       @RequestParam(required = false) Integer page,
                       HttpSession session,
                       Model model) {
        User_24162004 user = currentUser(session);
        Boolean activeOnly = null;
        String cleanActiveFilter = ValidationUtil_24162004.trimToNull(activeFilter);
        if ("active".equalsIgnoreCase(cleanActiveFilter)) {
            activeOnly = Boolean.TRUE;
        } else if ("inactive".equalsIgnoreCase(cleanActiveFilter)) {
            activeOnly = Boolean.FALSE;
        } else {
            cleanActiveFilter = null;
        }

        int currentPage = ValidationUtil_24162004.parsePage(page);
        Page<Category_24162004> pageData = categoryService.findPaginatedForUser(
                user.getUserId(), q, flowType, activeOnly, currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        int totalPages = Math.max(1, pageData.getTotalPages());
        if (currentPage > totalPages) {
            currentPage = totalPages;
            pageData = categoryService.findPaginatedForUser(
                    user.getUserId(), q, flowType, activeOnly, currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        }

        model.addAttribute("categories", pageData.getContent());
        model.addAttribute("keyword", ValidationUtil_24162004.trimToNull(q));
        model.addAttribute("selectedFlowType", ValidationUtil_24162004.trimToNull(flowType));
        model.addAttribute("selectedActiveFilter", cleanActiveFilter);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCategories", pageData.getTotalElements());
        model.addAttribute("pageSize", Constant_24162004.CRUD_PAGE_SIZE);
        model.addAttribute("activeNav", "categories");
        model.addAttribute("pageTitle", "Quản lý danh mục tài chính | MyLedger");
        return "categories/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        Category_24162004 blank = new Category_24162004();
        blank.setFlowType(Constant_24162004.FLOW_EXPENSE);
        blank.setIconColor("#2563eb");
        blank.setMonthlyQuota(new BigDecimal("2000000"));
        blank.setActive(true);

        model.addAttribute("categoryForm", blank);
        model.addAttribute("editMode", false);
        model.addAttribute("activeNav", "categories");
        model.addAttribute("pageTitle", "Thêm danh mục tài chính | MyLedger");
        return "categories/form";
    }

    @GetMapping("/detail")
    public String detail(@RequestParam(required = false) Integer id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes,
                         Model model) {
        User_24162004 user = currentUser(session);
        Optional<Category_24162004> opt = categoryService.findByIdVisible(id, user.getUserId());
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy danh mục yêu cầu.");
            return "redirect:/categories";
        }
        model.addAttribute("categoryItem", opt.get());
        model.addAttribute("categoryTasks", taskService.findByCategoryAndUser(id, user.getUserId()));
        model.addAttribute("activeNav", "categories");
        model.addAttribute("pageTitle", "Chi tiết danh mục | MyLedger");
        return "categories/detail";
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam(required = false) Integer id,
                           HttpSession session,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        User_24162004 user = currentUser(session);
        Optional<Category_24162004> opt = categoryService.findByIdVisible(id, user.getUserId());
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy danh mục cần chỉnh sửa.");
            return "redirect:/categories";
        }
        model.addAttribute("categoryForm", opt.get());
        model.addAttribute("editMode", true);
        model.addAttribute("activeNav", "categories");
        model.addAttribute("pageTitle", "Cập nhật danh mục tài chính | MyLedger");
        return "categories/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer categoryId,
                       @RequestParam(required = false) String categoryName,
                       @RequestParam(required = false) String categoryCode,
                       @RequestParam(required = false) String flowType,
                       @RequestParam(required = false) String monthlyQuota,
                       @RequestParam(required = false) String iconColor,
                       @RequestParam(required = false) String description,
                       @RequestParam(required = false) String active,
                       HttpSession session,
                       RedirectAttributes redirectAttributes,
                       Model model) {
        User_24162004 user = currentUser(session);
        boolean activeFlag = "true".equalsIgnoreCase(active) || "on".equalsIgnoreCase(active);

        try {
            Category_24162004 saved = categoryService.saveCategory(
                    categoryId, categoryName, categoryCode, flowType,
                    monthlyQuota, iconColor, description, activeFlag, user);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    categoryId != null
                            ? "Đã cập nhật danh mục \"" + saved.getCategoryName() + "\"."
                            : "Đã thêm mới danh mục \"" + saved.getCategoryName() + "\".");
            return "redirect:/categories";
        } catch (IllegalArgumentException ex) {
            Category_24162004 formState = new Category_24162004();
            formState.setCategoryId(categoryId);
            formState.setCategoryName(ValidationUtil_24162004.trim(categoryName));
            formState.setCategoryCode(ValidationUtil_24162004.trim(categoryCode));
            formState.setFlowType(ValidationUtil_24162004.trimToNull(flowType) != null ? flowType : "EXPENSE");
            formState.setIconColor(ValidationUtil_24162004.trimToNull(iconColor) != null ? iconColor : "#2563eb");
            formState.setDescription(ValidationUtil_24162004.trim(description));
            formState.setActive(activeFlag);
            try {
                formState.setMonthlyQuota(ValidationUtil_24162004.parseMoney(monthlyQuota, "Định mức", true));
            } catch (IllegalArgumentException ignored) {
                formState.setMonthlyQuota(BigDecimal.ZERO);
            }

            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("categoryForm", formState);
            model.addAttribute("editMode", categoryId != null);
            model.addAttribute("activeNav", "categories");
            model.addAttribute("pageTitle", categoryId != null ? "Cập nhật danh mục tài chính | MyLedger" : "Thêm danh mục tài chính | MyLedger");
            return "categories/form";
        }
    }

    @GetMapping("/delete")
    public String deleteConfirm(@RequestParam(required = false) Integer id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User_24162004 user = currentUser(session);
        Optional<Category_24162004> opt = categoryService.findByIdVisible(id, user.getUserId());
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy danh mục cần xóa.");
            return "redirect:/categories";
        }
        model.addAttribute("categoryItem", opt.get());
        model.addAttribute("activeNav", "categories");
        model.addAttribute("pageTitle", "Xác nhận xóa danh mục | MyLedger");
        return "categories/delete";
    }

    @PostMapping("/delete")
    public String deleteExecute(@RequestParam Integer id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User_24162004 user = currentUser(session);
        try {
            categoryService.deleteCategory(id, user.getUserId());
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã xóa danh mục #" + id + " khỏi hệ thống.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/categories";
    }

    private User_24162004 currentUser(HttpSession session) {
        return (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
    }
}
