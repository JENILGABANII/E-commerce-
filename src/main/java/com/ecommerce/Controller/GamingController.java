package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GamingController {
    
    @GetMapping("/gaming")
    public String gamingPage() {
        return "gaming";
    }

}
