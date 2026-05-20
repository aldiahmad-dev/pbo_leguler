package com.smartsubs.subtracker.controller;

import com.smartsubs.subtracker.model.User;
import com.smartsubs.subtracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login") public String loginPage() { return "login"; }

    @GetMapping("/register") public String registerPage(Model model) {
        model.addAttribute("user", new User()); return "register";
    }

    @PostMapping("/register") public String registerUser(User user) {
        if (userRepository.findByUsername(user.getUsername()) != null) return "redirect:/register?error";
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        userRepository.save(user);
        return "redirect:/login?success";
    }
}