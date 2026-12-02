
package com.safeher.safeher.controller;

import com.safeher.safeher.entity.User;
import com.safeher.safeher.entity.EmergencyContact;
import com.safeher.safeher.service.UserService;
import com.safeher.safeher.service.EmergencyContactService;

import jakarta.validation.Valid;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EmergencyContactController {

    private final EmergencyContactService contactService;
    private final UserService userService;

    public EmergencyContactController(
            EmergencyContactService contactService,
            UserService userService) {

        this.contactService = contactService;
        this.userService = userService;
    }

    // Get logged-in user
    private User getLoggedInUser(UserDetails userDetails) {

        if (userDetails == null) {
            throw new IllegalStateException(
                    "User authentication is required"
            );
        }

        return userService.getUserByEmail(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException(
                        "User account not found"
                ));
    }

    // Display Emergency Contacts
    @GetMapping("/emergency-contacts")
    public String showContacts(
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = getLoggedInUser(userDetails);

        if (!model.containsAttribute("contact")) {
            model.addAttribute("contact", new EmergencyContact());
        }

        model.addAttribute(
                "contacts",
                contactService.getContactsForUser(user)
        );

        return "emergency-contacts";
    }

    // Add Emergency Contact
    @PostMapping("/emergency-contacts")
    public String addContact(
            @Valid @ModelAttribute("contact") EmergencyContact contact,
            BindingResult result,
            @AuthenticationPrincipal UserDetails userDetails,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(userDetails);

        if (result.hasErrors()) {

            model.addAttribute(
                    "contacts",
                    contactService.getContactsForUser(user)
            );

            return "emergency-contacts";
        }

        try {

            contactService.saveContact(contact, user);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Emergency contact added successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );

        }

        return "redirect:/emergency-contacts";
    }

    // Delete Emergency Contact
    @PostMapping("/emergency-contacts/delete/{id}")
    public String deleteContact(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(userDetails);

        try {

            contactService.deleteContact(id, user.getId());

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Emergency contact deleted successfully!"
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    e.getMessage()
            );
        }

        return "redirect:/emergency-contacts";
    }
}
