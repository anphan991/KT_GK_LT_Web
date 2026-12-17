package lt_web.service;

import lt_web.entity.User_24162004;
import lt_web.model.DashboardSummary_24162004;

import java.time.LocalDate;

public interface DashboardService_24162004 {

    DashboardSummary_24162004 buildDashboard(User_24162004 user, LocalDate startDate, LocalDate endDate);
}
