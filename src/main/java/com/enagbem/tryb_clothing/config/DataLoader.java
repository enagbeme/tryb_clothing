package com.enagbem.tryb_clothing.config;

import com.enagbem.tryb_clothing.model.Product;
import com.enagbem.tryb_clothing.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner loadData(ProductRepository productRepository) {
        return args -> {
            // Only add sample products if the database is empty
            if (productRepository.count() == 0) {
                // TRYB T-Shirt
                Product tShirt = new Product();
                tShirt.setName("TRYB T-Shirt");
                tShirt.setDescription("Black t-shirt, part of the TRYB Origins Collection");
                tShirt.setPrice(29.99);
                tShirt.setImageUrl("/images/tryb-tshirt.png");
                tShirt.setCategory("Clothing");
                tShirt.setCulturalTheme("TRYB Origins");
                tShirt.setStockQuantity(100);
                productRepository.save(tShirt);

                // TRYB Tote Bag
                Product toteBag = new Product();
                toteBag.setName("TRYB Tote Bag");
                toteBag.setDescription("Natural cotton tote, part of the TRYB Origins Collection");
                toteBag.setPrice(19.99);
                toteBag.setImageUrl("/images/tryb-tote.png");
                toteBag.setCategory("Accessories");
                toteBag.setCulturalTheme("TRYB Origins");
                toteBag.setStockQuantity(150);
                productRepository.save(toteBag);
            }
        };
    }
}