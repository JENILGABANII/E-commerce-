package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GroceryController {
    
    @GetMapping("/grocery")
    public String grocerypage() {
        return "grocery";
    }

}
