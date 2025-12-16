package com.ecommerce.Controller;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.EmailService;

@Controller
public class ForgotPasswordController {

    private final UserRepository userRepository;
    private final EmailService emailService;

    public ForgotPasswordController(UserRepository userRepository, EmailService emailService) {
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String handleForgotPassword(@RequestParam("email") String email, Model model, @RequestParam(value = "baseUrl", required = false) String baseUrl) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            model.addAttribute("errorMessage", "No account found with that email.");
            return "forgot-password";
        }

        User user = userOpt.get();
        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
        userRepository.save(user);

        String appUrl = baseUrl != null && !baseUrl.isBlank() ? baseUrl : "http://localhost:8080";
        String resetLink = appUrl + "/reset-password?token=" + token;
        boolean sent = emailService.sendPasswordResetEmail(email, resetLink);
        if (sent) {
            model.addAttribute("successMessage", "A password reset link has been sent to your email.");
        } else {
            model.addAttribute("errorMessage", "Could not send email. Please try again later or contact support.");
        }
        return "forgot-password";
    }
}