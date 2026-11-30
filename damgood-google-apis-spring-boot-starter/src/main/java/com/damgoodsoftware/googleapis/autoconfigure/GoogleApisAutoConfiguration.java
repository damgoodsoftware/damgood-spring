package com.damgoodsoftware.googleapis.autoconfigure;

import com.google.auth.oauth2.GoogleCredentials;
import java.io.IOException;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;

/**
 * Auto-configures shared Google API credentials using Application Default Credentials.
 */
@AutoConfiguration
@ConditionalOnClass(GoogleCredentials.class)
@EnableConfigurationProperties(GoogleApisProperties.class)
public class GoogleApisAutoConfiguration {

    @Bean
    @Lazy
    @ConditionalOnMissingBean(GoogleCredentials.class)
    public GoogleCredentials googleCredentials() throws IOException {
        return GoogleCredentials.getApplicationDefault();
    }
}
