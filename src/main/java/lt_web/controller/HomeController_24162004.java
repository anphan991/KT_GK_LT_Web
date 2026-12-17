package lt_web.controller;

import jakarta.servlet.http.HttpSession;
import lt_web.entity.User_24162004;
import lt_web.service.DashboardService_24162004;
import lt_web.service.UserService_24162004;
import lt_web.util.Constant_24162004;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController_24162004 {

    private final DashboardService_24162004 dashboardService;
    private final UserService_24162004 userService;

    public HomeController_24162004(DashboardService_24162004 dashboardService,
                                   UserService_24162004 userService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    @GetMapping({"/", "/home"})
    public String home(HttpSession session, Model model) {
        User_24162004 current = extractSessionUser(session);
        if (current != null) {
            User_24162004 fresh = userService.findById(current.getUserId()).orElse(current);
            session.setAttribute(Constant_24162004.SESSION_USER, fresh);
            model.addAttribute("summary", dashboardService.buildDashboard(fresh, null, null));
        }
        model.addAttribute("activeNav", "home");
        model.addAttribute("isHomePage", true);
        model.addAttribute("pageTitle", "Trang chủ | MyLedger");
        return "home";
    }

    @GetMapping("/products")
    public String products(HttpSession session, Model model) {
        if (extractSessionUser(session) != null) {
            return "redirect:/dashboard";
        }
        model.addAttribute("activeNav", "products");
        model.addAttribute("pageTitle", "Giới thiệu tính năng | MyLedger");
        return "products";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("pageTitle", "Từ chối truy cập | MyLedger");
        return "access-denied";
    }

    private User_24162004 extractSessionUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
    }
}
