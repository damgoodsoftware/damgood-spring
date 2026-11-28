package com.damgoodsoftware.subscriber.validation;

import com.damgoodsoftware.subscriber.SubscriberPolicy;
import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.annotation.EnabledSource;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates typed subscriber sources against the subscriber settings.
 */
public class EnabledSubscriberSourceValidator implements ConstraintValidator<EnabledSource, SubscriberSource> {

    private final SubscriberPolicy policy;

    public EnabledSubscriberSourceValidator(SubscriberPolicy policy) {
        this.policy = policy;
    }

    @Override
    public boolean isValid(SubscriberSource value, ConstraintValidatorContext context) {
        return value == null || policy.isSourceEnabled(value);
    }
}
