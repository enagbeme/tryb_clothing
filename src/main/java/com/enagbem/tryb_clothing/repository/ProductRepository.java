package com.enagbem.tryb_clothing.repository;

import com.enagbem.tryb_clothing.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String keyword);
    List<Product> findByCategory(String category);
    List<Product> findByCulturalTheme(String culturalTheme);
}