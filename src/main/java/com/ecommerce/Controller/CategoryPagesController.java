package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CategoryPagesController {

    @GetMapping("/smartphones")
    public String smartphones() {
        return "smartphones";
    }

    @GetMapping("/laptops")
    public String laptops() {
        return "laptop";
    }

    @GetMapping("/audio")
    public String audio() {
        return "audio";
    }

    @GetMapping("/smartwatches")
    public String smartwatches() {
        return "smartwatches";
    }
}
