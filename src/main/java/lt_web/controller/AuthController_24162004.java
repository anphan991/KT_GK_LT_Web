package lt_web.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lt_web.entity.FinancialWallet_24162004;
import lt_web.entity.User_24162004;
import lt_web.service.UserService_24162004;
import lt_web.service.WalletService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AuthController_24162004 {

    private final UserService_24162004 userService;
    private final WalletService_24162004 walletService;

    public AuthController_24162004(UserService_24162004 userService,
                                   WalletService_24162004 walletService) {
        this.userService = userService;
        this.walletService = walletService;
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String username,
                            HttpSession session,
                            Model model) {
        User_24162004 existing = session != null
                ? (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER)
                : null;
        if (existing != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("username", ValidationUtil_24162004.trim(username));
        model.addAttribute("activeNav", "login");
        model.addAttribute("pageTitle", "Đăng nhập | MyLedger");
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam(required = false) String username,
                          @RequestParam(required = false) String password,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        try {
            User_24162004 authenticated = userService.authenticate(username, password);
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(Constant_24162004.SESSION_USER, authenticated);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đăng nhập thành công. Xin chào " + authenticated.getDisplayName() + ".");
            return "redirect:/dashboard";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("username", ValidationUtil_24162004.trim(username));
            model.addAttribute("activeNav", "login");
            model.addAttribute("pageTitle", "Đăng nhập | MyLedger");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session, Model model) {
        User_24162004 existing = session != null
                ? (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER)
                : null;
        if (existing != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("monthlyBudgetLimit", "");
        model.addAttribute("activeNav", "register");
        model.addAttribute("pageTitle", "Đăng ký tài khoản | MyLedger");
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam(required = false) String username,
                             @RequestParam(required = false) String email,
                             @RequestParam(required = false) String fullname,
                             @RequestParam(required = false) String phone,
                             @RequestParam(required = false) String monthlyBudgetLimit,
                             @RequestParam(required = false) String password,
                             @RequestParam(required = false) String confirmPassword,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        try {
            User_24162004 created = userService.registerUser(
                    username, email, fullname, phone, monthlyBudgetLimit, password, confirmPassword);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đăng ký thành công tài khoản " + created.getUsername() + ". Vui lòng đăng nhập.");
            return "redirect:/login?username=" + created.getUsername();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("username", ValidationUtil_24162004.trim(username));
            model.addAttribute("email", ValidationUtil_24162004.trim(email));
            model.addAttribute("fullname", ValidationUtil_24162004.trim(fullname));
            model.addAttribute("phone", ValidationUtil_24162004.trim(phone));
            model.addAttribute("monthlyBudgetLimit", ValidationUtil_24162004.trim(monthlyBudgetLimit));
            model.addAttribute("activeNav", "register");
            model.addAttribute("pageTitle", "Đăng ký tài khoản | MyLedger");
            return "register";
        }
    }

    @RequestMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_INFO,
                "Bạn đã đăng xuất khỏi hệ thống.");
        return "redirect:/home";
    }

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User_24162004 sessionUser = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
        User_24162004 fresh = userService.findById(sessionUser.getUserId()).orElse(sessionUser);
        session.setAttribute(Constant_24162004.SESSION_USER, fresh);

        populateProfileWallets(model, fresh.getUserId());
        model.addAttribute("profileUser", fresh);
        model.addAttribute("activeNav", "profile");
        model.addAttribute("pageTitle", "Hồ sơ cá nhân | MyLedger");
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam(required = false) String fullname,
                                @RequestParam(required = false) String email,
                                @RequestParam(required = false) String phone,
                                @RequestParam(required = false) String monthlyBudgetLimit,
                                @RequestParam(required = false) String newPassword,
                                @RequestParam(value = "avatarFile", required = false) MultipartFile avatarFile,
                                HttpSession session,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        User_24162004 sessionUser = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
        try {
            User_24162004 updated = userService.updateProfile(
                    sessionUser.getUserId(), fullname, email, phone, monthlyBudgetLimit, newPassword, avatarFile);
            session.setAttribute(Constant_24162004.SESSION_USER, updated);
            redirectAttributes.addFlashAttribute(Constant_24162004.SESSION_FLASH_SUCCESS,
                    "Đã cập nhật hồ sơ cá nhân và hạn mức ngân sách.");
            return "redirect:/profile";
        } catch (IllegalArgumentException ex) {
            User_24162004 fallback = userService.findById(sessionUser.getUserId()).orElse(sessionUser);
            populateProfileWallets(model, fallback.getUserId());
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("profileUser", fallback);
            model.addAttribute("activeNav", "profile");
            model.addAttribute("pageTitle", "Hồ sơ cá nhân | MyLedger");
            return "profile";
        }
    }

    private void populateProfileWallets(Model model, Integer userId) {
        List<FinancialWallet_24162004> wallets = walletService.findAllForUser(userId);
        model.addAttribute("wallets", wallets);
        model.addAttribute("formattedTotalBalance",
                ValidationUtil_24162004.formatVnd(walletService.calculateTotalBalance(wallets)));
    }
}
