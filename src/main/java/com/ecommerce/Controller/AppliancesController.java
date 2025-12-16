package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AppliancesController {
    
    @GetMapping("/appliances")
    public String appliancesPage() {
        return "appliances";
    }
}
