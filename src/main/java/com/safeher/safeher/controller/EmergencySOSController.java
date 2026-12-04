
package com.safeher.safeher.controller;

import com.safeher.safeher.entity.User;
import com.safeher.safeher.service.UserService;
import com.safeher.safeher.service.EmergencyContactService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

@Controller
public class EmergencySOSController {

    private final UserService userService;
    private final EmergencyContactService contactService;

    public EmergencySOSController(
            UserService userService,
            EmergencyContactService contactService) {

        this.userService = userService;
        this.contactService = contactService;
    }

    @GetMapping("/emergency-sos")
    public String showSOSPage(
            Model model,
            @AuthenticationPrincipal UserDetails userDetails) {

        User user = userService
                .getUserByEmail(userDetails.getUsername())
                .orElseThrow();

        model.addAttribute(
                "contacts",
                contactService.getContactsForUser(user)
        );

        return "emergency-sos";
    }
}
