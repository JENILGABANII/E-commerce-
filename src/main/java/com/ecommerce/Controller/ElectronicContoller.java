package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;



@Controller
public class ElectronicContoller {

@GetMapping("/electronics")
    public String electronics() {
        return "electronics";
    }
}

