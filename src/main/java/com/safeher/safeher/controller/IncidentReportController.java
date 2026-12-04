
package com.safeher.safeher.controller;

import com.safeher.safeher.entity.IncidentReport;
import com.safeher.safeher.service.IncidentReportService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class IncidentReportController {

    private final IncidentReportService reportService;

    public IncidentReportController(
            IncidentReportService reportService) {

        this.reportService = reportService;
    }

    // Display Incident Report Form
    @GetMapping("/incident-report")
    public String showReportForm(Model model) {

        if (!model.containsAttribute("report")) {
            model.addAttribute("report", new IncidentReport());
        }

        return "incident-report";
    }

    // Submit Incident Report
    @PostMapping("/incident-report")
    public String submitReport(
            @Valid @ModelAttribute("report") IncidentReport report,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        // Check validation errors
        if (result.hasErrors()) {
            return "incident-report";
        }

        try {

            reportService.saveReport(report);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your incident report has been submitted successfully!"
            );

            return "redirect:/incident-report";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "errorMessage",
                    e.getMessage()
            );

            return "incident-report";
        }
    }
}
