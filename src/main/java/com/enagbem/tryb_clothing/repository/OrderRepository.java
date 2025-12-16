package com.enagbem.tryb_clothing.repository;

import com.enagbem.tryb_clothing.model.Order;
import com.enagbem.tryb_clothing.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByOrderDateDesc(User user);
    List<Order> findByEmailOrderByOrderDateDesc(String email);
    Order findByOrderNumber(String orderNumber);
}