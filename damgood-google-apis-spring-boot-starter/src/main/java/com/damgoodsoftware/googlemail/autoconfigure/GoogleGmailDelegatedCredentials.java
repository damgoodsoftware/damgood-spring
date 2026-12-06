package com.damgoodsoftware.googlemail.autoconfigure;

import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequestFactory;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.UrlEncodedContent;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.http.json.JsonHttpContent;
import com.google.api.client.json.JsonObjectParser;
import com.google.api.client.json.gson.GsonFactory;
import com.google.auth.ServiceAccountSigner;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.auth.oauth2.OAuth2Credentials;
import com.google.auth.oauth2.OAuth2CredentialsWithRefresh;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

final class GoogleGmailDelegatedCredentials {

    private static final String IAM_CREDENTIALS_SCOPE = "https://www.googleapis.com/auth/cloud-platform";
    private static final String IAM_SIGN_JWT_URL =
            "https://iamcredentials.googleapis.com/v1/projects/-/serviceAccounts/";
    private static final String OAUTH_TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String JWT_BEARER_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:jwt-bearer";
    private static final String GMAIL_SEND_SCOPE = "https://www.googleapis.com/auth/gmail.send";
    private static final long JWT_LIFETIME_SECONDS = 3600;
    private static final GsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    private GoogleGmailDelegatedCredentials() {}

    static OAuth2Credentials create(GoogleCredentials adcCredentials, String delegatedUser) throws IOException {
        return create(adcCredentials, delegatedUser, new NetHttpTransport(), Clock.systemUTC());
    }

    static OAuth2Credentials create(
            GoogleCredentials adcCredentials, String delegatedUser, HttpTransport transport, Clock clock)
            throws IOException {
        if (!(adcCredentials instanceof ServiceAccountSigner signer)) {
            throw missingSignerException();
        }

        String serviceAccountEmail = signer.getAccount();
        if (serviceAccountEmail == null || serviceAccountEmail.isBlank()) {
            throw missingSignerException();
        }

        GoogleCredentials iamCredentials = adcCredentials.createScoped(Collections.singleton(IAM_CREDENTIALS_SCOPE));
        return OAuth2CredentialsWithRefresh.newBuilder()
                .setRefreshHandler(
                        () -> refreshAccessToken(iamCredentials, serviceAccountEmail, delegatedUser, transport, clock))
                .build();
    }

    private static AccessToken refreshAccessToken(
            GoogleCredentials iamCredentials,
            String serviceAccountEmail,
            String delegatedUser,
            HttpTransport transport,
            Clock clock)
            throws IOException {
        Instant now = clock.instant();
        String signedJwt = signJwt(iamCredentials, serviceAccountEmail, delegatedUser, now, transport);
        return exchangeSignedJwt(signedJwt, now, transport);
    }

    private static String signJwt(
            GoogleCredentials iamCredentials,
            String serviceAccountEmail,
            String delegatedUser,
            Instant now,
            HttpTransport transport)
            throws IOException {
        Map<String, Object> claims = new LinkedHashMap<>();
        claims.put("iss", serviceAccountEmail);
        claims.put("sub", delegatedUser);
        claims.put("scope", GMAIL_SEND_SCOPE);
        claims.put("aud", OAUTH_TOKEN_URL);
        claims.put("iat", now.getEpochSecond());
        claims.put("exp", now.getEpochSecond() + JWT_LIFETIME_SECONDS);

        Map<String, String> body = Collections.singletonMap("payload", JSON_FACTORY.toString(claims));
        HttpRequestFactory requestFactory = transport.createRequestFactory(request -> {
            new HttpCredentialsAdapter(iamCredentials).initialize(request);
            request.setParser(new JsonObjectParser(JSON_FACTORY));
        });
        String encodedServiceAccount =
                URLEncoder.encode(serviceAccountEmail, StandardCharsets.UTF_8).replace("+", "%20");
        GenericUrl url = new GenericUrl(IAM_SIGN_JWT_URL + encodedServiceAccount + ":signJwt");
        Map<?, ?> response = requestFactory
                .buildPostRequest(url, new JsonHttpContent(JSON_FACTORY, body))
                .execute()
                .parseAs(Map.class);

        Object signedJwt = response == null ? null : response.get("signedJwt");
        if (!(signedJwt instanceof String value) || value.isBlank()) {
            throw new IOException("IAM Credentials signJwt response did not contain signedJwt.");
        }
        return value;
    }

    private static AccessToken exchangeSignedJwt(String signedJwt, Instant now, HttpTransport transport)
            throws IOException {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("grant_type", JWT_BEARER_GRANT_TYPE);
        form.put("assertion", signedJwt);

        Map<?, ?> response = transport
                .createRequestFactory(request -> request.setParser(new JsonObjectParser(JSON_FACTORY)))
                .buildPostRequest(new GenericUrl(OAUTH_TOKEN_URL), new UrlEncodedContent(form))
                .execute()
                .parseAs(Map.class);

        Object accessToken = response == null ? null : response.get("access_token");
        Object expiresIn = response == null ? null : response.get("expires_in");

        if (!(accessToken instanceof String tokenValue)
                || tokenValue.isBlank()
                || !(expiresIn instanceof Number expiresInValue)
                || expiresInValue.longValue() <= 0) {
            throw new IOException("OAuth token response did not contain a valid access_token and expires_in.");
        }
        return new AccessToken(tokenValue, Date.from(now.plusSeconds(expiresInValue.longValue())));
    }

    private static IllegalStateException missingSignerException() {
        return new IllegalStateException("damgood.google.gmail.delegated-user requires Application Default "
                + "Credentials that implement ServiceAccountSigner and expose a service-account email. Configure "
                + "a service account and grant the runtime identity iam.serviceAccounts.signJwt permission "
                + "(typically roles/iam.serviceAccountTokenCreator); also authorize its OAuth client ID for "
                + "gmail.send in Workspace Admin.");
    }
}
