package com.damgoodsoftware.subscriber.annotation;

import com.damgoodsoftware.subscriber.validation.EnabledStringSourceValidator;
import com.damgoodsoftware.subscriber.validation.EnabledSubscriberSourceValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Validates a source against the subscriber signup settings.
 */
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = {
        EnabledStringSourceValidator.class,
        EnabledSubscriberSourceValidator.class
})
public @interface EnabledSource {

    String message() default "Subscriptions are currently closed for this source";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}