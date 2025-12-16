package com.enagbem.tryb_clothing.service;

import com.enagbem.tryb_clothing.dto.AddressDto;
import com.enagbem.tryb_clothing.model.Address;
import com.enagbem.tryb_clothing.model.User;
import com.enagbem.tryb_clothing.repository.AddressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;

    public AddressService(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    public List<Address> getUserAddresses(User user) {
        return addressRepository.findByUserOrderByIsDefaultDesc(user);
    }

    public Address getAddressById(Long id) {
        return addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));
    }

    @Transactional
    public Address createAddress(AddressDto addressDto, User user) {
        Address address = new Address();
        updateAddressFromDto(address, addressDto);
        address.setUser(user);

        if (addressDto.isDefault()) {
            clearExistingDefaultAddress(user);
        }

        return addressRepository.save(address);
    }

    @Transactional
    public Address updateAddress(Long id, AddressDto addressDto, User user) {
        Address address = getAddressById(id);
        
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to address");
        }

        updateAddressFromDto(address, addressDto);

        if (addressDto.isDefault()) {
            clearExistingDefaultAddress(user);
        }

        return addressRepository.save(address);
    }

    @Transactional
    public void deleteAddress(Long id, User user) {
        Address address = getAddressById(id);
        
        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized access to address");
        }

        addressRepository.delete(address);
    }

    private void updateAddressFromDto(Address address, AddressDto addressDto) {
        address.setStreetAddress(addressDto.getStreetAddress());
        address.setCity(addressDto.getCity());
        address.setState(addressDto.getState());
        address.setZipCode(addressDto.getZipCode());
        address.setCountry(addressDto.getCountry());
        address.setDefault(addressDto.isDefault());
    }

    private void clearExistingDefaultAddress(User user) {
        Address currentDefault = addressRepository.findByUserAndIsDefaultTrue(user);
        if (currentDefault != null) {
            currentDefault.setDefault(false);
            addressRepository.save(currentDefault);
        }
    }

    public Address getDefaultAddress(User user) {
        return addressRepository.findByUserAndIsDefaultTrue(user);
    }
}