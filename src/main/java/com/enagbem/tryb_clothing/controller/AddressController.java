package com.enagbem.tryb_clothing.controller;

import com.enagbem.tryb_clothing.dto.AddressDto;
import com.enagbem.tryb_clothing.model.Address;
import com.enagbem.tryb_clothing.model.User;
import com.enagbem.tryb_clothing.service.AddressService;
import com.enagbem.tryb_clothing.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserService userService;

    public AddressController(AddressService addressService, UserService userService) {
        this.addressService = addressService;
        this.userService = userService;
    }

    @GetMapping
    public String listAddresses(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Address> addresses = addressService.getUserAddresses(user);
        model.addAttribute("addresses", addresses);
        model.addAttribute("newAddress", new AddressDto());

        return "addresses/list";
    }

    @PostMapping
    public String addAddress(@Valid @ModelAttribute("newAddress") AddressDto addressDto,
                           BindingResult result,
                           Model model,
                           Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        if (result.hasErrors()) {
            User user = userService.findByEmail(principal.getName()).orElseThrow();
            List<Address> addresses = addressService.getUserAddresses(user);
            model.addAttribute("addresses", addresses);
            return "addresses/list";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        addressService.createAddress(addressDto, user);
        return "redirect:/addresses";
    }

    @GetMapping("/{id}/edit")
    public String editAddressForm(@PathVariable Long id, Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Address address = addressService.getAddressById(id);
        
        if (!address.getUser().getId().equals(user.getId())) {
            return "redirect:/addresses";
        }

        AddressDto addressDto = new AddressDto();
        addressDto.setId(address.getId());
        addressDto.setStreetAddress(address.getStreetAddress());
        addressDto.setCity(address.getCity());
        addressDto.setState(address.getState());
        addressDto.setZipCode(address.getZipCode());
        addressDto.setCountry(address.getCountry());
        addressDto.setDefault(address.isDefault());

        model.addAttribute("addressDto", addressDto);
        return "addresses/edit";
    }

    @PostMapping("/{id}")
    public String updateAddress(@PathVariable Long id,
                              @Valid @ModelAttribute("addressDto") AddressDto addressDto,
                              BindingResult result,
                              Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        if (result.hasErrors()) {
            return "addresses/edit";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        addressService.updateAddress(id, addressDto, user);
        return "redirect:/addresses";
    }

    @PostMapping("/{id}/delete")
    public String deleteAddress(@PathVariable Long id, Principal principal) {
        if (principal == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        addressService.deleteAddress(id, user);
        return "redirect:/addresses";
    }

    @PostMapping("/{id}/set-default")
    @ResponseBody
    public ResponseEntity<?> setDefaultAddress(@PathVariable Long id, Principal principal) {
        if (principal == null) {
            return ResponseEntity.badRequest().body("User not authenticated");
        }

        try {
            User user = userService.findByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            AddressDto addressDto = new AddressDto();
            addressDto.setDefault(true);
            addressService.updateAddress(id, addressDto, user);

            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}