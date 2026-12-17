package lt_web.controller;

import jakarta.servlet.http.HttpSession;
import lt_web.entity.User_24162004;
import lt_web.model.DashboardSummary_24162004;
import lt_web.service.DashboardService_24162004;
import lt_web.service.UserService_24162004;
import lt_web.util.Constant_24162004;
import lt_web.util.ValidationUtil_24162004;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
public class DashboardController_24162004 {

    private final DashboardService_24162004 dashboardService;
    private final UserService_24162004 userService;

    public DashboardController_24162004(DashboardService_24162004 dashboardService,
                                        UserService_24162004 userService) {
        this.dashboardService = dashboardService;
        this.userService = userService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate,
                            HttpSession session,
                            Model model) {
        User_24162004 sessionUser = (User_24162004) session.getAttribute(Constant_24162004.SESSION_USER);
        User_24162004 freshUser = userService.findById(sessionUser.getUserId()).orElse(sessionUser);
        session.setAttribute(Constant_24162004.SESSION_USER, freshUser);

        LocalDate parsedStart = ValidationUtil_24162004.parseOptionalDate(startDate);
        LocalDate parsedEnd = ValidationUtil_24162004.parseOptionalDate(endDate);

        if (!ValidationUtil_24162004.isBlank(startDate) && parsedStart == null) {
            model.addAttribute("filterWarning", "Ngày bắt đầu không đúng định dạng yyyy-MM-dd.");
        } else if (!ValidationUtil_24162004.isBlank(endDate) && parsedEnd == null) {
            model.addAttribute("filterWarning", "Ngày kết thúc không đúng định dạng yyyy-MM-dd.");
        } else if (parsedStart != null && parsedEnd != null && parsedStart.isAfter(parsedEnd)) {
            model.addAttribute("filterWarning",
                    "Ngày bắt đầu lớn hơn ngày kết thúc nên hệ thống đã tự động đảo lại khoảng ngày hợp lệ.");
            LocalDate tmp = parsedStart;
            parsedStart = parsedEnd;
            parsedEnd = tmp;
        }

        DashboardSummary_24162004 summary = dashboardService.buildDashboard(freshUser, parsedStart, parsedEnd);

        model.addAttribute("summary", summary);
        model.addAttribute("dashboardUser", freshUser);
        model.addAttribute("startDate", parsedStart != null ? parsedStart.toString() : "");
        model.addAttribute("endDate", parsedEnd != null ? parsedEnd.toString() : "");
        model.addAttribute("activeNav", "dashboard");
        model.addAttribute("pageTitle", "Tổng quan tài chính cá nhân | MyLedger");
        return "dashboard";
    }
}
