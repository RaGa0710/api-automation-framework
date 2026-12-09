package com.example.api.utils;

import com.example.api.pojos.auth.TokenResponse;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.time.Duration;
import java.time.Instant;

/**
 * Gets an OAuth 2.0 access token (client credentials), caches it, and refreshes it
 * shortly before it expires, so long runs never fail halfway with a 401.
 *
 * Tests never handle tokens themselves: AuthFilter calls getToken() on every request.
 */
public final class TokenManager {

    /** Refresh this long before the real expiry, so a token never dies mid-request. */
    private static final Duration REFRESH_BUFFER = Duration.ofSeconds(60);

    private static String accessToken;
    private static Instant expiresAt = Instant.EPOCH;

    private TokenManager() {
    }

    /**
     * Returns a valid token. synchronized so parallel threads don't all refresh at once.
     */
    public static synchronized String getToken() {
        if (accessToken == null || Instant.now().isAfter(expiresAt.minus(REFRESH_BUFFER))) {
            fetchNewToken();
        }
        return accessToken;
    }

    /** Forces the next getToken() call to fetch a new token (used after an unexpected 401). */
    public static synchronized void invalidate() {
        accessToken = null;
        expiresAt = Instant.EPOCH;
    }

    private static void fetchNewToken() {
        // Plain RestAssured (not SerenityRest), so the client secret is not written to the report.
        RequestSpecification request = RestAssured.given()
                .contentType(ContentType.URLENC)
                .formParam("grant_type", "client_credentials")
                .formParam("client_id", ConfigReader.secret("API_CLIENT_ID"))
                .formParam("client_secret", ConfigReader.secret("API_CLIENT_SECRET"));

        String scope = ConfigReader.get("auth.scope", "");
        if (!scope.isEmpty()) {
            request.formParam("scope", scope);
        }

        Response response = request.post(ConfigReader.get("auth.token.url"));
        if (response.statusCode() != 200) {
            throw new IllegalStateException(
                    "Token request failed with status " + response.statusCode());
        }

        TokenResponse token = response.as(TokenResponse.class);
        accessToken = token.getAccessToken();
        expiresAt = Instant.now().plusSeconds(token.getExpiresIn());
    }
}
