
package com.safeher.safeher.controller;

import com.safeher.safeher.entity.User;
import com.safeher.safeher.service.SafeJourneyService;
import com.safeher.safeher.service.UserService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/safe-journey")
public class SafeJourneyController {

    private final SafeJourneyService journeyService;
    private final UserService userService;

    public SafeJourneyController(
            SafeJourneyService journeyService,
            UserService userService) {

        this.journeyService = journeyService;
        this.userService = userService;
    }

    // Get currently logged-in user
    private User getLoggedInUser(UserDetails userDetails) {

        return userService.getUserByEmail(userDetails.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    // Display Safe Journey page
    @GetMapping
    public String showJourneys(
            @AuthenticationPrincipal UserDetails userDetails,
            Model model) {

        User user = getLoggedInUser(userDetails);

        model.addAttribute(
                "journeys",
                journeyService.getUserJourneys(user));

        return "safe-journey";
    }

    // Create a new journey
    @PostMapping("/create")
    public String createJourney(
            @RequestParam String destination,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime expectedArrivalTime,

            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {

            User user = getLoggedInUser(userDetails);

            journeyService.createJourney(
                    destination,
                    startTime,
                    expectedArrivalTime,
                    user);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your journey has been created successfully!");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/safe-journey";
    }

    // Mark journey as safe
    @PostMapping("/safe/{id}")
    public String markSafe(
            @PathVariable Long id,

            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {

            journeyService.markAsSafe(
                    id,
                    getLoggedInUser(userDetails));

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Great! Your journey is marked as safe.");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/safe-journey";
    }

    // Extend journey arrival time
    @PostMapping("/extend/{id}")
    public String extendJourney(
            @PathVariable Long id,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime newArrivalTime,

            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        try {

            journeyService.extendJourney(
                    id,
                    newArrivalTime,
                    getLoggedInUser(userDetails));

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Your journey time has been extended.");

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/safe-journey";
    }
}
