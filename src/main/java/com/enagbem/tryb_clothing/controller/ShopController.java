package com.enagbem.tryb_clothing.controller;

import com.enagbem.tryb_clothing.model.Product;
import com.enagbem.tryb_clothing.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ShopController {

    private final ProductService productService;

    @Autowired
    public ShopController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/shop")
    public String showShopPage(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String theme,
            @RequestParam(required = false) String search,
            Model model) {
        
        List<Product> products;

        if (search != null && !search.trim().isEmpty()) {
            products = productService.searchProducts(search);
        } else if (category != null && !category.equals("all")) {
            products = productService.getProductsByCategory(category);
        } else if (theme != null && !theme.equals("all")) {
            products = productService.getProductsByCulturalTheme(theme);
        } else {
            products = productService.getAllProducts();
        }

        model.addAttribute("products", products);
        return "shop";
    }
}