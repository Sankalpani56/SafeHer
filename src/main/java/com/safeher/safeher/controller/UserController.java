
package com.safeher.safeher.controller;

import com.safeher.safeher.entity.User;
import com.safeher.safeher.service.UserService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Display Registration Page
    @GetMapping("/register")
    public String showRegisterForm(Model model) {

        model.addAttribute("user", new User());

        return "register";
    }

    // Process Registration
    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult result,
            Model model) {

        // Check validation errors
        if (result.hasErrors()) {
            return "register";
        }

        try {

            // Register user
            userService.registerUser(user);

            return "redirect:/register?success";

        } catch (RuntimeException e) {

            // Display duplicate email error
            if ("Email already exists!".equals(e.getMessage())) {

                result.rejectValue(
                        "email",
                        "duplicate",
                        "This email address is already registered"
                );

            } else {

                model.addAttribute(
                        "errorMessage",
                        "Registration failed. Please try again."
                );
            }

            return "register";
        }
    }

    // Display Login Page
    @GetMapping("/login")
    public String showLoginPage() {

        return "login";
    }

}
