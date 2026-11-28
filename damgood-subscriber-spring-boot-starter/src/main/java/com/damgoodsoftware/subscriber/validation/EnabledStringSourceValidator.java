package com.damgoodsoftware.subscriber.validation;

import com.damgoodsoftware.subscriber.SubscriberPolicy;
import com.damgoodsoftware.subscriber.annotation.EnabledSource;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates string source slugs against the subscriber settings.
 */
public class EnabledStringSourceValidator implements ConstraintValidator<EnabledSource, String> {

    private final SubscriberPolicy policy;

    public EnabledStringSourceValidator(SubscriberPolicy policy) {
        this.policy = policy;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || policy.isSourceEnabled(value);
    }
}
