package com.brandonsimon.recipefinder.controller;

import com.brandonsimon.recipefinder.dto.RegistrationForm;
import com.brandonsimon.recipefinder.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal UserDetails user) {
        return user != null ? "redirect:/" : "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(@AuthenticationPrincipal UserDetails user, Model model) {
        if (user != null) {
            return "redirect:/";
        }
        model.addAttribute("form", new RegistrationForm());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult errors,
                           RedirectAttributes redirect) {
        userService.validateRegistration(form, errors);
        if (errors.hasErrors()) {
            form.setPassword(null);
            form.setConfirmPassword(null);
            return "auth/register";
        }
        userService.register(form);
        redirect.addFlashAttribute("message", "Account created. Log in to start saving your searches.");
        redirect.addFlashAttribute("username", form.getUsername().trim());
        return "redirect:/login";
    }
}
