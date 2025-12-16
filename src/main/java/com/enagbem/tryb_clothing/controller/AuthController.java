package com.enagbem.tryb_clothing.controller;

import com.enagbem.tryb_clothing.dto.UserRegistrationDto;
import com.enagbem.tryb_clothing.dto.GuestUserDto;
import com.enagbem.tryb_clothing.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginPage(Model model) {
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        if (!model.containsAttribute("userRegistrationDto")) {
            model.addAttribute("userRegistrationDto", new UserRegistrationDto());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("userRegistrationDto") UserRegistrationDto registrationDto,
                             BindingResult result,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        if (result.hasErrors()) {
            model.addAttribute("validationErrors", result.getAllErrors());
            return "auth/register";
        }

        try {
            userService.registerNewUser(registrationDto);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful!");
            return "redirect:/";
        } catch (RuntimeException e) {
            if (e.getMessage() != null && e.getMessage().contains("Email already exists")) {
                result.rejectValue("email", "error.email", "An account already exists for this email.");
            } else {
                result.reject("error.global", "An unexpected error occurred. Please try again.");
            }
            model.addAttribute("validationErrors", result.getAllErrors());
            return "auth/register";
        }
    }

    @GetMapping("/guest-checkout")
    public String showGuestCheckoutPage(Model model) {
        if (!model.containsAttribute("guestUserDto")) {
            model.addAttribute("guestUserDto", new GuestUserDto());
        }
        return "auth/guest-checkout";
    }

    @PostMapping("/guest-checkout")
    public String processGuestCheckout(@Valid @ModelAttribute("guestUserDto") GuestUserDto guestUserDto,
                                     BindingResult result,
                                     RedirectAttributes redirectAttributes,
                                     Model model) {
        if (result.hasErrors()) {
            model.addAttribute("validationErrors", result.getAllErrors());
            return "auth/guest-checkout";
        }

        try {
            userService.createGuestUser(guestUserDto);
            redirectAttributes.addFlashAttribute("successMessage", "Guest checkout initiated!");
            return "redirect:/checkout";
        } catch (RuntimeException e) {
            result.rejectValue("email", "error.email", "An error occurred during guest checkout.");
            model.addAttribute("validationErrors", result.getAllErrors());
            return "auth/guest-checkout";
        }
    }
}