package com.ecommerce.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class MobilesController {

    @GetMapping("/mobiles")
    public String mobiles(@RequestParam(required = false) String brand, Model model) {
        // pass the selected brand to the template (if any) so the view can highlight/filter
        model.addAttribute("selectedBrand", brand == null ? "all" : brand);
        return "mobiles";
    }
}
