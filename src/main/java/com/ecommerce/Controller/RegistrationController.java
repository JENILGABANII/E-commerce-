package com.ecommerce.Controller;

import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
        public String register(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) String confirmPassword,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String address,
            RedirectAttributes redirectAttrs
        ) {
        // Basic validation
        if (userRepository.existsByEmail(email)) {
            redirectAttrs.addFlashAttribute("registerError", "Email already registered");
            return "redirect:/register?registered=exists";
        }

        if (confirmPassword != null && !password.equals(confirmPassword)) {
            redirectAttrs.addFlashAttribute("registerError", "Passwords do not match");
            return "redirect:/register?error=password_mismatch";
        }

       
        User u = new User(email, password, "ROLE_USER", username);
        // populate additional fields if provided
        if (fullName != null && !fullName.isBlank()) u.setName(fullName.trim());
        if (username != null && !username.isBlank()) u.setUsername(username.trim());
        if (phone != null && !phone.isBlank()) u.setPhone(phone.trim());
        if (address != null && !address.isBlank()) u.setAddress(address.trim());

        userRepository.save(u);

        redirectAttrs.addFlashAttribute("registerSuccess", true);
        return "redirect:/?registered=true";
    }

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";
    }

    @PostMapping("/oauth2/google")
    public String handleGoogleOauth(@RequestParam("credential") String credential,
                                    RedirectAttributes redirectAttrs) {
                                        
        redirectAttrs.addFlashAttribute("oauthRegister", true);
        return "redirect:/";
    }
}

