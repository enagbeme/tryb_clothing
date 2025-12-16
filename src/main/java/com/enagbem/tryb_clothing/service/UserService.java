package com.enagbem.tryb_clothing.service;

import com.enagbem.tryb_clothing.dto.CheckoutDto;
import com.enagbem.tryb_clothing.dto.UserRegistrationDto;
import com.enagbem.tryb_clothing.dto.GuestUserDto;
import com.enagbem.tryb_clothing.model.User;
import com.enagbem.tryb_clothing.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User registerNewUser(UserRegistrationDto registrationDto) {
        String normalizedEmail = registrationDto.getEmail().toLowerCase().trim();
        
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setFirstName(registrationDto.getFirstName());
        user.setLastName(registrationDto.getLastName());
        user.setEmail(normalizedEmail);
        user.setPassword(registrationDto.getPassword());
        user.setGuest(false);

        return userRepository.save(user);
    }

    @Transactional
    public User registerNewUser(CheckoutDto checkoutDto) {
        String normalizedEmail = checkoutDto.getEmail().toLowerCase().trim();
        
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setFirstName(checkoutDto.getFirstName());
        user.setLastName(checkoutDto.getLastName());
        user.setEmail(normalizedEmail);
        user.setPassword(checkoutDto.getPassword());
        user.setGuest(false);

        return userRepository.save(user);
    }

    @Transactional
    public User createGuestUser(GuestUserDto guestUserDto) {
        User user = new User();
        user.setFirstName(guestUserDto.getFirstName());
        user.setLastName(guestUserDto.getLastName());
        user.setEmail(guestUserDto.getEmail());
        user.setPassword("");
        user.setGuest(true);

        return userRepository.save(user);
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}