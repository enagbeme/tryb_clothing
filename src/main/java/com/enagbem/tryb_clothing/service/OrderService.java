package com.enagbem.tryb_clothing.service;

import com.enagbem.tryb_clothing.dto.CheckoutDto;
import com.enagbem.tryb_clothing.model.*;
import com.enagbem.tryb_clothing.repository.OrderRepository;
import com.enagbem.tryb_clothing.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserService userService;
    private final AddressService addressService;

    public OrderService(OrderRepository orderRepository,
                       ProductRepository productRepository,
                       UserService userService,
                       AddressService addressService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.userService = userService;
        this.addressService = addressService;
    }

    @Transactional
    public Order createOrder(CheckoutDto checkoutDto, List<OrderItem> orderItems, User user) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus(Order.OrderStatus.PENDING);
        
        // Set user information
        if (user != null) {
            order.setUser(user);
            order.setEmail(user.getEmail());
            order.setFirstName(user.getFirstName());
            order.setLastName(user.getLastName());
        } else {
            order.setEmail(checkoutDto.getEmail());
            order.setFirstName(checkoutDto.getFirstName());
            order.setLastName(checkoutDto.getLastName());
        }

        // Set shipping address
        Address shippingAddress;
        if (user != null && checkoutDto.getSavedAddressId() != null) {
            shippingAddress = addressService.getAddressById(checkoutDto.getSavedAddressId());
        } else {
            shippingAddress = new Address();
            shippingAddress.setStreetAddress(checkoutDto.getStreetAddress());
            shippingAddress.setCity(checkoutDto.getCity());
            shippingAddress.setState(checkoutDto.getState());
            shippingAddress.setZipCode(checkoutDto.getZipCode());
            shippingAddress.setCountry(checkoutDto.getCountry());
            if (user != null) {
                shippingAddress.setUser(user);
            }
        }
        order.setShippingAddress(shippingAddress);

        // Add order items and calculate total
        double total = 0.0;
        for (OrderItem item : orderItems) {
            item.setOrder(order);
            total += item.getSubtotal();
        }
        order.setItems(orderItems);
        order.setTotalAmount(total);

        // Set create account flag for guest checkout
        order.setCreateAccount(checkoutDto.isCreateAccount());

        // Save the order
        return orderRepository.save(order);
    }

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public List<Order> getOrdersByEmail(String email) {
        return orderRepository.findByEmailOrderByOrderDateDesc(email);
    }

    public Order getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    private String generateOrderNumber() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Transactional
    public void updateOrderStatus(Order order, Order.OrderStatus status) {
        order.setStatus(status);
        orderRepository.save(order);
    }
}