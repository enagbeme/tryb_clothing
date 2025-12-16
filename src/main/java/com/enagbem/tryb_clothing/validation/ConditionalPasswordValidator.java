package com.enagbem.tryb_clothing.validation;

import com.enagbem.tryb_clothing.dto.CheckoutDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ConditionalPasswordValidator implements ConstraintValidator<ValidCheckoutPassword, CheckoutDto> {

    @Override
    public void initialize(ValidCheckoutPassword constraintAnnotation) {
    }

    @Override
    public boolean isValid(CheckoutDto checkoutDto, ConstraintValidatorContext context) {
        if (!checkoutDto.isCreateAccount()) {
            return true; // Password not required if not creating account
        }
        
        // Password is required and must not be blank when creating account
        return checkoutDto.getPassword() != null && !checkoutDto.getPassword().trim().isEmpty();
    }
}