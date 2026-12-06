package com.damgoodsoftware.googlemail.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

import com.damgoodsoftware.googleapis.autoconfigure.GoogleApisAutoConfiguration;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.auth.ServiceAccountSigner;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.auth.oauth2.OAuth2CredentialsWithRefresh;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.context.ConfigurationPropertiesAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class GoogleGmailDelegatedCredentialsTest {

    private static final String SERVICE_ACCOUNT_EMAIL = "runtime@example.iam.gserviceaccount.com";
    private static final String DELEGATED_USER = "mailbox@example.com";
    private static final Instant NOW = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    private static final String CLOUD_PLATFORM_SCOPE = "https://www.googleapis.com/auth/cloud-platform";
    private static final String GMAIL_SEND_SCOPE = "https://www.googleapis.com/auth/gmail.send";
    private static final String JWT_BEARER_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:jwt-bearer";

    private final TestClock clock = new TestClock(NOW);

    @Test
    void signsExpectedClaimsAndExchangesJwtForRefreshableToken() throws IOException {
        RecordingHttpTransport transport = new RecordingHttpTransport(
                "{\"signedJwt\":\"signed-assertion\"}",
                "{\"access_token\":\"gmail-token\",\"expires_in\":3600,\"token_type\":\"Bearer\"}");

        OAuth2Credentials credentials = GoogleGmailDelegatedCredentials.create(
                serviceAccountCredentials(SERVICE_ACCOUNT_EMAIL), DELEGATED_USER, transport, clock);

        assertThat(credentials).isInstanceOf(OAuth2CredentialsWithRefresh.class);
        assertThat(credentials.getRequestMetadata(URI.create("https://gmail.googleapis.com/")))
                .containsEntry("Authorization", List.of("Bearer gmail-token"));
        assertThat(credentials.getAccessToken().getExpirationTime()).isEqualTo(Date.from(NOW.plusSeconds(3600)));
        assertThat(transport.requests).hasSize(2);

        CapturedRequest signRequest = transport.requests.get(0);
        assertThat(signRequest.method()).isEqualTo("POST");
        assertThat(signRequest.url())
                .isEqualTo("https://iamcredentials.googleapis.com/v1/projects/-/serviceAccounts/"
                        + "runtime@example.iam.gserviceaccount.com:signJwt");
        assertThat(signRequest.headers()).containsEntry("Authorization", "Bearer adc-token");

        Map<?, ?> signBody = GsonFactory.getDefaultInstance().fromString(signRequest.body(), Map.class);
        Map<?, ?> claims = GsonFactory.getDefaultInstance().fromString((String) signBody.get("payload"), Map.class);
        assertThat(claims.get("iss")).isEqualTo(SERVICE_ACCOUNT_EMAIL);
        assertThat(claims.get("sub")).isEqualTo(DELEGATED_USER);
        assertThat(claims.get("scope")).isEqualTo(GMAIL_SEND_SCOPE);
        assertThat(claims.get("aud")).isEqualTo("https://oauth2.googleapis.com/token");
        assertThat(((Number) claims.get("iat")).longValue()).isEqualTo(NOW.getEpochSecond());
        assertThat(((Number) claims.get("exp")).longValue()).isEqualTo(NOW.getEpochSecond() + 3600);

        CapturedRequest tokenRequest = transport.requests.get(1);
        assertThat(tokenRequest.url()).isEqualTo("https://oauth2.googleapis.com/token");
        assertThat(tokenRequest.contentType()).startsWith("application/x-www-form-urlencoded");
        assertThat(parseForm(tokenRequest.body()))
                .containsEntry("grant_type", JWT_BEARER_GRANT_TYPE)
                .containsEntry("assertion", "signed-assertion");
    }

    @Test
    void refreshHandlerSignsAndExchangesAgainWhenAskedToRefresh() throws IOException {
        RecordingHttpTransport transport = new RecordingHttpTransport(
                "{\"signedJwt\":\"first-assertion\"}",
                "{\"access_token\":\"first-token\",\"expires_in\":3600}",
                "{\"signedJwt\":\"second-assertion\"}",
                "{\"access_token\":\"second-token\",\"expires_in\":3600}");
        OAuth2Credentials credentials = GoogleGmailDelegatedCredentials.create(
                serviceAccountCredentials(SERVICE_ACCOUNT_EMAIL), DELEGATED_USER, transport, clock);

        assertThat(credentials.getRequestMetadata(URI.create("https://gmail.googleapis.com/")))
                .containsEntry("Authorization", List.of("Bearer first-token"));
        assertThat(credentials.refreshAccessToken().getTokenValue()).isEqualTo("second-token");
        assertThat(transport.requests).hasSize(4);
        assertThat(parseForm(transport.requests.get(3).body())).containsEntry("assertion", "second-assertion");
    }

    @Test
    void failsClearlyWhenAdcDoesNotProvideServiceAccountSigner() {
        GoogleCredentials credentials =
                GoogleCredentials.create(new AccessToken("adc-token", Date.from(NOW.plusSeconds(3600))));

        assertThatThrownBy(() -> GoogleGmailDelegatedCredentials.create(
                        credentials, DELEGATED_USER, new RecordingHttpTransport(), clock))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ServiceAccountSigner")
                .hasMessageContaining("iam.serviceAccounts.signJwt");
    }

    @Test
    void failsClearlyWhenSignerDoesNotExposeServiceAccountEmail() {
        assertThatThrownBy(() -> GoogleGmailDelegatedCredentials.create(
                        serviceAccountCredentials(" "), DELEGATED_USER, new RecordingHttpTransport(), clock))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("service-account email");
    }

    @Test
    void gmailAutoConfigurationUsesCloudPlatformCredentialsForDelegatedMode() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        ConfigurationPropertiesAutoConfiguration.class,
                        GoogleApisAutoConfiguration.class,
                        GoogleGmailAutoConfiguration.class))
                .withUserConfiguration(DelegatedCredentialsConfiguration.class)
                .withPropertyValues("damgood.google.gmail.delegated-user=" + DELEGATED_USER)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(GoogleGmailProperties.class).delegatedUser())
                            .isEqualTo(DELEGATED_USER);
                    context.getBean(Gmail.class);
                    verify(context.getBean(GoogleCredentials.class))
                            .createScoped(Collections.singleton(CLOUD_PLATFORM_SCOPE));
                });
    }

    @Test
    void blankDelegatedUserKeepsGmailScopedAdcBehavior() {
        new ApplicationContextRunner()
                .withConfiguration(AutoConfigurations.of(
                        ConfigurationPropertiesAutoConfiguration.class,
                        GoogleApisAutoConfiguration.class,
                        GoogleGmailAutoConfiguration.class))
                .withUserConfiguration(DelegatedCredentialsConfiguration.class)
                .withPropertyValues("damgood.google.gmail.delegated-user= ")
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    context.getBean(Gmail.class);
                    verify(context.getBean(GoogleCredentials.class))
                            .createScoped(Collections.singleton(GMAIL_SEND_SCOPE));
                });
    }

    private static GoogleCredentials serviceAccountCredentials(String serviceAccountEmail) {
        GoogleCredentials credentials =
                mock(GoogleCredentials.class, withSettings().extraInterfaces(ServiceAccountSigner.class));
        when(((ServiceAccountSigner) credentials).getAccount()).thenReturn(serviceAccountEmail);
        when(credentials.createScoped(anyCollection()))
                .thenReturn(GoogleCredentials.create(new AccessToken("adc-token", Date.from(NOW.plusSeconds(3600)))));
        return credentials;
    }

    private static Map<String, String> parseForm(String form) {
        Map<String, String> values = new LinkedHashMap<>();
        for (String pair : form.split("&")) {
            String[] parts = pair.split("=", 2);
            values.put(
                    URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    URLDecoder.decode(parts[1], StandardCharsets.UTF_8));
        }
        return values;
    }

    @Configuration(proxyBeanMethods = false)
    static class DelegatedCredentialsConfiguration {

        @Bean
        GoogleCredentials googleCredentials() {
            return serviceAccountCredentials(SERVICE_ACCOUNT_EMAIL);
        }
    }

    private static final class TestClock extends Clock {

        private final Instant instant;

        private TestClock(Instant instant) {
            this.instant = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(instant, zone);
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }

    private static final class RecordingHttpTransport extends HttpTransport {

        private final Deque<String> responses = new ArrayDeque<>();
        private final List<CapturedRequest> requests = new ArrayList<>();

        private RecordingHttpTransport(String... responses) {
            this.responses.addAll(List.of(responses));
        }

        @Override
        protected LowLevelHttpRequest buildRequest(String method, String url) {
            return new LowLevelHttpRequest() {

                private final Map<String, String> headers = new LinkedHashMap<>();

                @Override
                public void addHeader(String name, String value) {
                    headers.put(name, value);
                }

                @Override
                public LowLevelHttpResponse execute() throws IOException {
                    ByteArrayOutputStream body = new ByteArrayOutputStream();
                    if (getStreamingContent() != null) {
                        getStreamingContent().writeTo(body);
                    }
                    requests.add(new CapturedRequest(
                            method, url, Map.copyOf(headers), getContentType(), body.toString(StandardCharsets.UTF_8)));
                    return new JsonResponse(responses.removeFirst());
                }
            };
        }
    }

    private record CapturedRequest(
            String method, String url, Map<String, String> headers, String contentType, String body) {}

    private static final class JsonResponse extends LowLevelHttpResponse {

        private final byte[] body;

        private JsonResponse(String body) {
            this.body = body.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public ByteArrayInputStream getContent() {
            return new ByteArrayInputStream(body);
        }

        @Override
        public String getContentEncoding() {
            return null;
        }

        @Override
        public long getContentLength() {
            return body.length;
        }

        @Override
        public String getContentType() {
            return "application/json";
        }

        @Override
        public String getStatusLine() {
            return "HTTP/1.1 200 OK";
        }

        @Override
        public int getStatusCode() {
            return 200;
        }

        @Override
        public String getReasonPhrase() {
            return "OK";
        }

        @Override
        public int getHeaderCount() {
            return 0;
        }

        @Override
        public String getHeaderName(int index) {
            return null;
        }

        @Override
        public String getHeaderValue(int index) {
            return null;
        }
    }
}
