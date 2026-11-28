package com.damgoodsoftware.subscriber.autoconfigure;

import com.damgoodsoftware.subscriber.SubscriberSource;
import com.damgoodsoftware.subscriber.annotation.EnableSubscriberSources;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.support.BeanDefinitionBuilder;
import org.springframework.beans.factory.support.BeanDefinitionReaderUtils;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.annotation.ImportBeanDefinitionRegistrar;
import org.springframework.core.type.AnnotationMetadata;

/** Registers the enum source catalog declared by {@link EnableSubscriberSources}. */
public final class SubscriberSourcesRegistrar implements ImportBeanDefinitionRegistrar {

    @Override
    @SuppressWarnings("unchecked")
    public void registerBeanDefinitions(
            AnnotationMetadata importingClassMetadata, @NonNull BeanDefinitionRegistry registry) {
        Map<String, Object> attributes =
                importingClassMetadata.getAnnotationAttributes(EnableSubscriberSources.class.getName());
        if (attributes == null) {
            return;
        }

        Class<?>[] declaredTypes = (Class<?>[]) attributes.get("value");
        List<Class<? extends SubscriberSource>> sourceTypes = new ArrayList<>(declaredTypes.length);
        for (Class<?> declaredType : declaredTypes) {
            if (!SubscriberSource.class.isAssignableFrom(declaredType)) {
                throw new IllegalArgumentException(
                        "@EnableSubscriberSources types must implement SubscriberSource: " + declaredType.getName());
            }
            if (!declaredType.isEnum()) {
                throw new IllegalArgumentException(
                        "@EnableSubscriberSources only accepts enum types: " + declaredType.getName());
            }
            sourceTypes.add((Class<? extends SubscriberSource>) declaredType);
        }

        if (!sourceTypes.isEmpty()) {
            var beanDefinition = BeanDefinitionBuilder.genericBeanDefinition(EnumSubscriberSourceCatalog.class)
                    .addConstructorArgValue(sourceTypes)
                    .getBeanDefinition();
            registry.registerBeanDefinition(
                    BeanDefinitionReaderUtils.generateBeanName(beanDefinition, registry), beanDefinition);
        }
    }
}
