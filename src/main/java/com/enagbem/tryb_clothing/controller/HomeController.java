package com.enagbem.tryb_clothing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping({"/", "/home"})
    public String showHomePage() {
        return "index";
    }

    @GetMapping("/browse-products")
    public String showProducts() {
        return "products";
    }

}