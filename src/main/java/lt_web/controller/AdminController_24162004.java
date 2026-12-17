package lt_web.controller;

import jakarta.servlet.http.HttpSession;
import lt_web.entity.Category_24162004;
import lt_web.entity.User_24162004;
import lt_web.service.AdminService_24162004;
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

import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController_24162004 {

    private final AdminService_24162004 adminService;

    public AdminController_24162004(AdminService_24162004 adminService) {
        this.adminService = adminService;
    }

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(Model model) {
        long totalUsers = adminService.countTotalUsers();
        long activeUsers = adminService.countActiveUsers();
        long lockedUsers = adminService.countLockedUsers();
        long adminUsers = adminService.countAdminUsers();
        long systemCategories = adminService.countSystemCategories();
        long activeSystemCategories = adminService.countActiveSystemCategories();

        Page<User_24162004> latestUsers = adminService.searchUsers(null, null, 1, 6);

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("lockedUsers", lockedUsers);
        model.addAttribute("adminUsers", adminUsers);
        model.addAttribute("systemCategories", systemCategories);
        model.addAttribute("activeSystemCategories", activeSystemCategories);
        model.addAttribute("users", latestUsers.getContent());
        model.addAttribute("activeAdminNav", "dashboard");
        model.addAttribute("adminHeading", "Tổng quan quản trị hệ thống");
        model.addAttribute("pageTitle", "Quản trị hệ thống | MyLedger");
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(required = false) String q,
                            @RequestParam(required = false) String role,
                            @RequestParam(required = false) Integer page,
                            Model model) {
        int currentPage = ValidationUtil_24162004.parsePage(page);
        Page<User_24162004> pageData = adminService.searchUsers(
                q, role, currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        int totalPages = Math.max(1, pageData.getTotalPages());
        if (currentPage > totalPages) {
            currentPage = totalPages;
            pageData = adminService.searchUsers(q, role, currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        }

        model.addAttribute("users", pageData.getContent());
        model.addAttribute("keyword", ValidationUtil_24162004.trimToNull(q));
        model.addAttribute("selectedRole", ValidationUtil_24162004.trimToNull(role));
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalUsers", pageData.getTotalElements());
        model.addAttribute("systemUserCount", adminService.countTotalUsers());
        model.addAttribute("activeUserCount", adminService.countActiveUsers());
        model.addAttribute("lockedUserCount", adminService.countLockedUsers());
        model.addAttribute("adminUserCount", adminService.countAdminUsers());
        model.addAttribute("activeAdminNav", "users");
        model.addAttribute("adminHeading", "Quản lý tài khoản người dùng");
        model.addAttribute("pageTitle", "Quản lý tài khoản | MyLedger");
        return "admin/users";
    }

    @GetMapping("/users/new")
    public String newUserForm(Model model) {
        User_24162004 blank = new User_24162004();
        blank.setRole(Constant_24162004.ROLE_USER);
        blank.setActive(true);

        model.addAttribute("userForm", blank);
        model.addAttribute("editMode", false);
        model.addAttribute("activeAdminNav", "user-new");
        model.addAttribute("adminHeading", "Thêm tài khoản mới");
        model.addAttribute("pageTitle", "Thêm tài khoản | MyLedger");
        return "admin/user-form";
    }

    @GetMapping("/users/edit")
    public String editUserForm(@RequestParam(required = false) Integer id,
                               RedirectAttributes redirectAttributes,
                               Model model) {
        Optional<User_24162004> opt = adminService.findUserById(id);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy tài khoản cần chỉnh sửa.");
            return "redirect:/admin/users";
        }
        model.addAttribute("userForm", opt.get());
        model.addAttribute("editMode", true);
        model.addAttribute("activeAdminNav", "users");
        model.addAttribute("adminHeading", "Cập nhật thông tin tài khoản");
        model.addAttribute("pageTitle", "Cập nhật tài khoản | MyLedger");
        return "admin/user-form";
    }

    @PostMapping("/users/save")
    public String saveUser(@RequestParam(required = false) Integer userId,
                           @RequestParam(required = false) String username,
                           @RequestParam(required = false) String fullname,
                           @RequestParam(required = false) String email,
                           @RequestParam(required = false) String phone,
                           @RequestParam(required = false) String role,
                           @RequestParam(required = false) String active,
                           @RequestParam(required = false) String password,
                           HttpSession session,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        boolean activeFlag = "true".equalsIgnoreCase(active) || "on".equalsIgnoreCase(active);
        try {
            User_24162004 saved = adminService.saveAdminUser(
                    userId, username, fullname, email, phone, role, activeFlag, password);

            User_24162004 sessionUser = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
            if (sessionUser != null && sessionUser.getUserId().equals(saved.getUserId())) {
                session.setAttribute(Constant_24162004.SESSION_USER, saved);
            }

            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    userId != null
                            ? "Đã cập nhật tài khoản " + saved.getUsername() + "."
                            : "Đã tạo tài khoản mới " + saved.getUsername() + ".");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException ex) {
            User_24162004 formState = new User_24162004();
            formState.setUserId(userId);
            formState.setUsername(ValidationUtil_24162004.trim(username));
            formState.setFullname(ValidationUtil_24162004.trim(fullname));
            formState.setEmail(ValidationUtil_24162004.trim(email));
            formState.setPhone(ValidationUtil_24162004.trim(phone));
            formState.setRole(Constant_24162004.ROLE_ADMIN.equalsIgnoreCase(role)
                    ? Constant_24162004.ROLE_ADMIN
                    : Constant_24162004.ROLE_USER);
            formState.setActive(activeFlag);

            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("userForm", formState);
            model.addAttribute("editMode", userId != null);
            model.addAttribute("activeAdminNav", userId != null ? "users" : "user-new");
            model.addAttribute("adminHeading", userId != null ? "Cập nhật thông tin tài khoản" : "Thêm tài khoản mới");
            model.addAttribute("pageTitle", "Quản lý tài khoản | MyLedger");
            return "admin/user-form";
        }
    }

    @PostMapping("/users/toggle-active")
    public String toggleUserActive(@RequestParam Integer id,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        User_24162004 currentAdmin = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
        try {
            User_24162004 updated = adminService.toggleUserActive(id, currentAdmin.getUserId());
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    updated.isActive()
                            ? "Đã kích hoạt tài khoản " + updated.getUsername() + "."
                            : "Đã tạm khóa tài khoản " + updated.getUsername() + ".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/users/delete")
    public String deleteUserConfirm(@RequestParam(required = false) Integer id,
                                    RedirectAttributes redirectAttributes,
                                    Model model) {
        Optional<User_24162004> opt = adminService.findUserById(id);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR,
                    "Không tìm thấy tài khoản cần xóa.");
            return "redirect:/admin/users";
        }
        model.addAttribute("targetUser", opt.get());
        model.addAttribute("activeAdminNav", "users");
        model.addAttribute("adminHeading", "Xác nhận xóa tài khoản");
        model.addAttribute("pageTitle", "Xóa tài khoản | MyLedger");
        return "admin/user-delete";
    }

    @PostMapping("/users/delete")
    public String deleteUserExecute(@RequestParam Integer id,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        User_24162004 currentAdmin = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
        try {
            adminService.deleteUser(id, currentAdmin.getUserId());
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã xóa tài khoản #" + id + " khỏi hệ thống.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/categories")
    public String systemCategories(@RequestParam(required = false) String q,
                                   @RequestParam(required = false) String flowType,
                                   @RequestParam(required = false) Integer editId,
                                   @RequestParam(required = false) Integer page,
                                   Model model) {
        int currentPage = ValidationUtil_24162004.parsePage(page);
        Page<Category_24162004> pageData = adminService.searchSystemCategories(
                q, flowType, currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        int totalPages = Math.max(1, pageData.getTotalPages());
        if (currentPage > totalPages) {
            currentPage = totalPages;
            pageData = adminService.searchSystemCategories(q, flowType, currentPage, Constant_24162004.CRUD_PAGE_SIZE);
        }

        Category_24162004 catForm = new Category_24162004();
        catForm.setFlowType(Constant_24162004.FLOW_EXPENSE);
        catForm.setIconColor("#1d4ed8");
        catForm.setActive(true);
        boolean editMode = false;
        if (editId != null) {
            Optional<Category_24162004> opt = adminService.findSystemCategoryById(editId);
            if (opt.isPresent()) {
                catForm = opt.get();
                editMode = true;
            }
        }

        model.addAttribute("categories", pageData.getContent());
        model.addAttribute("categoryForm", catForm);
        model.addAttribute("editMode", editMode);
        model.addAttribute("keyword", ValidationUtil_24162004.trimToNull(q));
        model.addAttribute("selectedFlowType", ValidationUtil_24162004.trimToNull(flowType));
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCategories", pageData.getTotalElements());
        model.addAttribute("activeAdminNav", "categories");
        model.addAttribute("adminHeading", "Danh mục mặc định hệ thống");
        model.addAttribute("pageTitle", "Danh mục mặc định | MyLedger");
        return "admin/categories";
    }

    @PostMapping("/categories/save")
    public String saveSystemCategory(@RequestParam(required = false) Integer categoryId,
                                     @RequestParam(required = false) String categoryName,
                                     @RequestParam(required = false) String categoryCode,
                                     @RequestParam(required = false) String flowType,
                                     @RequestParam(required = false) String iconColor,
                                     @RequestParam(required = false) String description,
                                     @RequestParam(required = false) String active,
                                     RedirectAttributes redirectAttributes) {
        boolean activeFlag = "true".equalsIgnoreCase(active) || "on".equalsIgnoreCase(active);
        try {
            Category_24162004 saved = adminService.saveSystemCategory(
                    categoryId, categoryName, categoryCode, flowType, iconColor, description, activeFlag);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    categoryId != null
                            ? "Đã cập nhật danh mục mẫu \"" + saved.getCategoryName() + "\"."
                            : "Đã thêm danh mục mẫu \"" + saved.getCategoryName() + "\".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/admin/categories";
    }

    @PostMapping("/categories/toggle-active")
    public String toggleSystemCategory(@RequestParam Integer id,
                                       RedirectAttributes redirectAttributes) {
        try {
            Category_24162004 updated = adminService.toggleSystemCategoryActive(id);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    updated.isActive()
                            ? "Đã bật danh mục mẫu \"" + updated.getCategoryName() + "\"."
                            : "Đã tạm ẩn danh mục mẫu \"" + updated.getCategoryName() + "\".");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_ERROR, ex.getMessage());
        }
        return "redirect:/admin/categories";
    }
}
