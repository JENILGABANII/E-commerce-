package com.ecommerce.Controller;

import java.time.Year;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

    private final UserRepository userRepository;

    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping({"/", "/index"})
    public String index() {
        return "index";
    }

    @GetMapping("/account")
    public String account(HttpSession session, Model model) {
        String sessionUser = Optional.ofNullable(session.getAttribute("username"))
                .map(Object::toString)
                .orElse(null);

        Optional<User> userOpt = Optional.empty();
        if (sessionUser != null) {
            // Try matching session value as email, then username
            userOpt = userRepository.findByEmail(sessionUser)
                    .or(() -> userRepository.findByUsername(sessionUser));
        }
        if (userOpt.isEmpty()) {
            userOpt = userRepository.findAll().stream().findFirst();
        }

        User user = userOpt.orElse(null);

        String displayName = user != null ?
                firstNonBlank(user.getName(), user.getUsername(), user.getEmail(), "User") : "User";
        String email = user != null ? firstNonBlank(user.getEmail(), "Not set") : "Not set";
        String phone = user != null ? firstNonBlank(user.getPhone(), "Add your phone") : "Add your phone";
        String address = user != null ? firstNonBlank(user.getAddress(), "Add your address") : "Add your address";
        String username = user != null ? firstNonBlank(user.getUsername(), "") : "";
        String initials = initialsFrom(displayName);

        model.addAttribute("displayName", displayName);
        model.addAttribute("email", email);
        model.addAttribute("phone", phone);
        model.addAttribute("address", address);
        model.addAttribute("username", username);
        model.addAttribute("initials", initials);
        model.addAttribute("joinedYear", Year.now().getValue());

        return "my-account";
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.trim().isEmpty()) {
                return v;
            }
        }
        return "";
    }

    private String initialsFrom(String value) {
        if (value == null || value.isBlank()) return "U";
        String[] parts = value.trim().split("\\s+");
        if (parts.length == 1) {
            return value.substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

}


