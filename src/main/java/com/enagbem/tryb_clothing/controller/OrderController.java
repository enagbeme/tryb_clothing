package com.enagbem.tryb_clothing.controller;

import com.enagbem.tryb_clothing.model.Order;
import com.enagbem.tryb_clothing.model.User;
import com.enagbem.tryb_clothing.service.OrderService;
import com.enagbem.tryb_clothing.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String listOrders(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Order> orders = orderService.getUserOrders(user);
        model.addAttribute("orders", orders);

        return "orders/list";
    }

    @GetMapping("/{orderNumber}")
    public String viewOrder(@PathVariable String orderNumber, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Order order = orderService.getOrderByNumber(orderNumber);

        // Verify the order belongs to the current user
        if (order == null || (order.getUser() != null && !order.getUser().getId().equals(user.getId()))) {
            return "redirect:/orders";
        }

        model.addAttribute("order", order);
        return "orders/detail";
    }

    @GetMapping("/track/{orderNumber}")
    public String trackOrder(@PathVariable String orderNumber, Model model) {
        Order order = orderService.getOrderByNumber(orderNumber);
        
        if (order == null) {
            return "redirect:/";
        }

        model.addAttribute("order", order);
        return "orders/track";
    }
}