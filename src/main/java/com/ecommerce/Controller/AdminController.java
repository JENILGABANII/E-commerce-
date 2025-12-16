package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin")
    public String adminIndex(Model model) {
        model.addAttribute("title", "Admin Dashboard");
        return "admin";
    }
}
