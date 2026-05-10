package com.taskflow.controller.web;

import com.taskflow.domain.entity.User;
import com.taskflow.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class DashboardWebController {

    private final DashboardService dashboardService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(@AuthenticationPrincipal User currentUser, Model model) {
        var dashboard = dashboardService.getDashboard(currentUser);
        model.addAttribute("dashboard", dashboard);
        model.addAttribute("user", currentUser);
        return "dashboard/index";
    }
}
