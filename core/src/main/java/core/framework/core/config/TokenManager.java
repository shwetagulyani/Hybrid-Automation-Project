package core.framework.core.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.http.ContentType;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import static io.restassured.RestAssured.given;

public class TokenManager {

    private static final long EXPIRY_BUFFER_MS = 30_000; // refresh 30s before actual expiry

    private static volatile TokenManager instance;

    private volatile String accessToken;
    private volatile String refreshToken;
    private volatile long accessTokenExpiryMs;

    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    private final ObjectMapper mapper = new ObjectMapper();
    private final ConfigManager config = ConfigManager.getInstance();

    private TokenManager() {
        login();
    }

    public static TokenManager getInstance() {
        if (instance == null) {
            synchronized (TokenManager.class) {
                if (instance == null) {
                    instance = new TokenManager();
                }
            }
        }
        return instance;
    }

    public String getAccessToken() {
        lock.readLock().lock();
        try {
            if (!isExpired()) {
                return accessToken;
            }
        } finally {
            lock.readLock().unlock();
        }

        // Token expired — refresh it (only one thread will actually do it)
        refresh();

        lock.readLock().lock();
        try {
            return accessToken;
        } finally {
            lock.readLock().unlock();
        }
    }

    private void login() {
        String baseUrl = config.get("api.base.url");
        String loginPath = config.get("auth.login.path");

        Map<String, String> body = Map.of(
                "username", config.get("auth.username"),
                "password", config.get("auth.password")
        );

        String response = given()
                .baseUri(baseUrl)
                .contentType(ContentType.JSON)
                .body(body)
                .post(loginPath)
                .then()
                .statusCode(200)
                .extract().asString();

        parseAndStoreTokens(response);
    }

    private void refresh() {
        lock.writeLock().lock();
        try {
            // Double-check: another thread may have already refreshed
            if (!isExpired()) return;

            String baseUrl = config.get("api.base.url");
            String refreshPath = config.get("auth.refresh.path");

            String response = given()
                    .baseUri(baseUrl)
                    .contentType(ContentType.JSON)
                    .body(Map.of("refreshToken", refreshToken, "expiresInMins", 30))
                    .post(refreshPath)
                    .then()
                    .statusCode(200)
                    .extract().asString();

            parseAndStoreTokens(response);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void parseAndStoreTokens(String responseBody) {
        try {
            JsonNode node = mapper.readTree(responseBody);
            accessToken = node.get("accessToken").asText();
            refreshToken = node.get("refreshToken").asText();
            accessTokenExpiryMs = parseExpiry(accessToken);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse auth token response", e);
        }
    }

    // JWT payload is the 2nd part (base64url encoded), contains "exp" in seconds
    private long parseExpiry(String jwt) throws Exception {
        String payload = jwt.split("\\.")[1];
        byte[] decoded = Base64.getUrlDecoder().decode(payload);
        JsonNode node = mapper.readTree(new String(decoded, StandardCharsets.UTF_8));
        return node.get("exp").asLong() * 1000L; // seconds → milliseconds
    }

    private boolean isExpired() {
        return System.currentTimeMillis() >= (accessTokenExpiryMs - EXPIRY_BUFFER_MS);
    }
}