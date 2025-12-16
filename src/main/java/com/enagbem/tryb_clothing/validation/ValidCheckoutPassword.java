package com.enagbem.tryb_clothing.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ConditionalPasswordValidator.class)
@Documented
public @interface ValidCheckoutPassword {
    String message() default "Password is required when creating an account";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}