package com.damgoodsoftware.subscriber.annotation;

import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.SubscriberSourceCatalog;
import com.damgoodsoftware.subscriber.autoconfigure.SubscriberSourcesRegistrar;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Import;

/**
 * Registers enum-based subscriber source types with the subscriber starter.
 *
 * <p>Custom, non-enum sources can be registered through a {@link SubscriberSourceCatalog} bean.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Import(SubscriberSourcesRegistrar.class)
public @interface EnableSubscriberSources {

    /**
     * Enum types implementing {@link SubscriberSource} whose constants are available to configuration.
     */
    Class<? extends SubscriberSource>[] value() default {};
}