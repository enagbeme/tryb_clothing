package com.enagbem.tryb_clothing.repository;

import com.enagbem.tryb_clothing.model.Address;
import com.enagbem.tryb_clothing.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUser(User user);
    Address findByUserAndIsDefaultTrue(User user);
    List<Address> findByUserOrderByIsDefaultDesc(User user);
}