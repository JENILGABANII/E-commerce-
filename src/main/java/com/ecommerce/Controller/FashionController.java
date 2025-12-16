package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
@Controller
public class FashionController {
    @GetMapping("/fashion")
    public String fashionPage() {
        // Serve the fashion template
        return "fashion";
    }
}
