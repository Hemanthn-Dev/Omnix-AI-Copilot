package com.ai.copilot.controller;

import com.ai.copilot.entity.AppUser;
import com.ai.copilot.repository.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.nio.charset.StandardCharsets;

@Controller
public class AuthController {
    private final AppUserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AppUserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    public static class RegistrationForm {
        @NotBlank
        @Size(min = 3, max = 40)
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Use letters, numbers, dot, underscore or hyphen only.")
        private String username;
        @NotBlank
        @Size(min = 10, max = 72, message = "Password must be between 10 and 72 characters.")
        private String password;
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/register")
    public String registerPage(@ModelAttribute("form") RegistrationForm form) { return "register"; }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegistrationForm form,
                           BindingResult errors, RedirectAttributes redirect) {
        if (!errors.hasErrors() && form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {\n            errors.rejectValue("password", "tooLong", "Password must be at most 72 UTF-8 bytes.");\n        }\n        if (!errors.hasErrors() && users.existsByUsername(form.getUsername().trim())) {
            errors.rejectValue("username", "duplicate", "That username is already taken.");
        }
        if (errors.hasErrors()) return "register";
        String username = form.getUsername().trim();
        users.save(new AppUser(username, passwordEncoder.encode(form.getPassword())));
        redirect.addFlashAttribute("registered", true);
        return "redirect:/login";
    }
}