package com.ecommerce.Controller;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;

@Controller
public class ResetPasswordController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ResetPasswordController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/reset-password")
    public String showResetPage(@RequestParam(value = "token", required = false) String token, Model model) {
        if (token == null || token.isEmpty()) {
            // Direct access without token - show form for logged-in user to change password
            return "reset-password";
        }
        
        Optional<User> userOpt = userRepository.findByResetToken(token);
        if (userOpt.isEmpty() || isExpired(userOpt.get())) {
            model.addAttribute("errorMessage", "This reset link is invalid or has expired.");
            return "forgot-password";
        }
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String handleReset(@RequestParam("token") String token,
            @RequestParam("password") String password,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model) {

        Optional<User> userOpt = userRepository.findByResetToken(token);
        if (userOpt.isEmpty() || isExpired(userOpt.get())) {
            model.addAttribute("errorMessage", "This reset link is invalid or has expired.");
            return "forgot-password";
        }

        if (!password.equals(confirmPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("errorMessage", "Passwords do not match.");
            return "reset-password";
        }

        User user = userOpt.get();
        user.setPassword(passwordEncoder.encode(password));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        userRepository.save(user);

        model.addAttribute("successMessage", "Password updated successfully. Please sign in.");
        return "login";
    }

    private boolean isExpired(User user) {
        return user.getResetTokenExpiry() == null || LocalDateTime.now().isAfter(user.getResetTokenExpiry());
    }
}