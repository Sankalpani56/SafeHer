
package com.safeher.safeher.controller;

import com.safeher.safeher.repository.UserRepository;
import com.safeher.safeher.service.IncidentReportService;
import com.safeher.safeher.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final IncidentReportService reportService;
    private final UserService userService;

    public AdminController(
            UserRepository userRepository,
            IncidentReportService reportService,
            UserService userService) {

        this.userRepository = userRepository;
        this.reportService = reportService;
        this.userService = userService;
    }

    // Display Admin Dashboard
    @GetMapping("/admin")
    public String showAdminDashboard(Model model) {

        // Total registered users
        model.addAttribute(
                "totalUsers",
                userRepository.count()
        );

        // Total incident reports
        model.addAttribute(
                "totalReports",
                reportService.getTotalReports()
        );

        // All incident reports - newest first
        model.addAttribute(
                "reports",
                reportService.getAllReports()
        );

        // All registered users
        model.addAttribute(
                "users",
                userRepository.findAll()
        );

        // User count
        model.addAttribute(
                "totalRegularUsers",
                userRepository.countByRole("USER")
        );

        // Admin count
        model.addAttribute(
                "totalAdmins",
                userRepository.countByRole("ADMIN")
        );

        return "admin-dashboard";
    }

    // Delete a registered user
    @PostMapping("/admin/delete-user/{id}")
    public String deleteUser(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            userService.deleteUser(id);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "User deleted successfully!"
            );

        } catch (RuntimeException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/admin";
    }
}
