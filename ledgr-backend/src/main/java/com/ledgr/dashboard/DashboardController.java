package com.ledgr.dashboard;

import com.ledgr.dashboard.dto.DashboardResponse;
import com.ledgr.user.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public DashboardResponse getDashboard(@AuthenticationPrincipal User user,
                                          @RequestParam(required = false) Integer month,
                                          @RequestParam(required = false) Integer year) {
        return dashboardService.getDashboard(user.getId(), month, year);
    }
}
