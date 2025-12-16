package com.enagbem.tryb_clothing.controller;

import com.enagbem.tryb_clothing.dto.CheckoutDto;
import com.enagbem.tryb_clothing.dto.UserRegistrationDto;
import com.enagbem.tryb_clothing.model.Address;
import com.enagbem.tryb_clothing.model.Order;
import com.enagbem.tryb_clothing.model.OrderItem;
import com.enagbem.tryb_clothing.model.User;
import com.enagbem.tryb_clothing.service.AddressService;
import com.enagbem.tryb_clothing.service.OrderService;
import com.enagbem.tryb_clothing.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final OrderService orderService;
    private final UserService userService;
    private final AddressService addressService;

    public CheckoutController(OrderService orderService,
                            UserService userService,
                            AddressService addressService) {
        this.orderService = orderService;
        this.userService = userService;
        this.addressService = addressService;
    }

    @GetMapping
    public String showCheckoutForm(Model model, Principal principal, HttpSession session) {
        @SuppressWarnings("unchecked")
        List<OrderItem> cartItems = (List<OrderItem>) session.getAttribute("cartItems");
        
        if (cartItems == null || cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        CheckoutDto checkoutDto = new CheckoutDto();
        
        // If user is logged in, pre-fill the form and get saved addresses
        if (principal != null) {
            User user = userService.findByEmail(principal.getName()).orElseThrow();
            checkoutDto.setFirstName(user.getFirstName());
            checkoutDto.setLastName(user.getLastName());
            checkoutDto.setEmail(user.getEmail());

            List<Address> savedAddresses = addressService.getUserAddresses(user);
            model.addAttribute("savedAddresses", savedAddresses);

            // Pre-fill with default address if available
            Address defaultAddress = addressService.getDefaultAddress(user);
            if (defaultAddress != null) {
                checkoutDto.setSavedAddressId(defaultAddress.getId());
                checkoutDto.setStreetAddress(defaultAddress.getStreetAddress());
                checkoutDto.setCity(defaultAddress.getCity());
                checkoutDto.setState(defaultAddress.getState());
                checkoutDto.setZipCode(defaultAddress.getZipCode());
                checkoutDto.setCountry(defaultAddress.getCountry());
            }
        }

        model.addAttribute("checkoutDto", checkoutDto);
        model.addAttribute("cartItems", cartItems);
        calculateOrderSummary(model, cartItems);

        return "checkout/checkout-form";
    }

    @PostMapping
    public String processCheckout(@Valid @ModelAttribute("checkoutDto") CheckoutDto checkoutDto,
                                BindingResult result,
                                Model model,
                                HttpSession session,
                                Principal principal) {
        @SuppressWarnings("unchecked")
        List<OrderItem> cartItems = (List<OrderItem>) session.getAttribute("cartItems");

        if (cartItems == null || cartItems.isEmpty()) {
            return "redirect:/cart";
        }

        if (result.hasErrors()) {
            model.addAttribute("cartItems", cartItems);
            calculateOrderSummary(model, cartItems);
            return "checkout/checkout-form";
        }

        User user = null;
        if (principal != null) {
            user = userService.findByEmail(principal.getName()).orElseThrow();
        }

        try {
            Order order = orderService.createOrder(checkoutDto, cartItems, user);

            // Handle guest user account creation if requested
            if (user == null && checkoutDto.isCreateAccount()) {
                UserRegistrationDto registrationDto = new UserRegistrationDto();
                registrationDto.setFirstName(checkoutDto.getFirstName());
                registrationDto.setLastName(checkoutDto.getLastName());
                registrationDto.setEmail(checkoutDto.getEmail());
                registrationDto.setPassword(checkoutDto.getPassword());
                userService.registerNewUser(registrationDto);
            }

            // Clear the cart
            session.removeAttribute("cartItems");

            return "redirect:/checkout/confirmation/" + order.getOrderNumber();
        } catch (Exception e) {
            model.addAttribute("error", "An error occurred while processing your order. Please try again.");
            model.addAttribute("cartItems", cartItems);
            calculateOrderSummary(model, cartItems);
            return "checkout/checkout-form";
        }
    }

    @GetMapping("/confirmation/{orderNumber}")
    public String showOrderConfirmation(@PathVariable String orderNumber, Model model) {
        Order order = orderService.getOrderByNumber(orderNumber);
        if (order == null) {
            return "redirect:/";
        }

        model.addAttribute("order", order);
        return "checkout/confirmation";
    }

    private void calculateOrderSummary(Model model, List<OrderItem> cartItems) {
        double subtotal = cartItems.stream()
                .mapToDouble(OrderItem::getSubtotal)
                .sum();
        
        // Add shipping cost calculation logic here if needed
        double shippingCost = 0.0;
        
        double total = subtotal + shippingCost;

        model.addAttribute("subtotal", subtotal);
        model.addAttribute("shippingCost", shippingCost);
        model.addAttribute("total", total);
    }
}