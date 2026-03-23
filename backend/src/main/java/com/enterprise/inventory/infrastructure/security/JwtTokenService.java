package com.enterprise.inventory.infrastructure.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

@ApplicationScoped
public class JwtTokenService {

    @Inject
    @ConfigProperty(name = "jwt.secret.key", defaultValue = "dev-secret-key-for-demo-only-change-in-production-min-256-bits-long!!")
    private String secretKey;

    @Inject
    @ConfigProperty(name = "mp.jwt.verify.issuer", defaultValue = "https://inventory.enterprise.com")
    private String issuer;

    @Inject
    @ConfigProperty(name = "jwt.expiry.seconds", defaultValue = "3600")
    private long expirySeconds;

    public String generateToken(String username, String role) {
        long now = Instant.now().getEpochSecond();
        long exp = now + expirySeconds;

        JsonArrayBuilder groupsArray = Json.createArrayBuilder().add(role);

        JsonObject header = Json.createObjectBuilder()
                .add("alg", "HS256")
                .add("typ", "JWT")
                .build();

        JsonObject payload = Json.createObjectBuilder()
                .add("iss", issuer)
                .add("sub", username)
                .add("upn", username)
                .add("groups", groupsArray)
                .add("aud", "inventory-service")
                .add("iat", now)
                .add("exp", exp)
                .add("jti", java.util.UUID.randomUUID().toString())
                .build();

        String headerEncoded = base64UrlEncode(header.toString().getBytes(StandardCharsets.UTF_8));
        String payloadEncoded = base64UrlEncode(payload.toString().getBytes(StandardCharsets.UTF_8));
        String content = headerEncoded + "." + payloadEncoded;

        String signature = sign(content);

        return content + "." + signature;
    }

    public boolean validateToken(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                return false;
            }

            String content = parts[0] + "." + parts[1];
            String expectedSignature = sign(content);
            if (!constantTimeEquals(parts[2], expectedSignature)) {
                return false;
            }

            String payloadJson = new String(base64UrlDecode(parts[1]), StandardCharsets.UTF_8);
            JsonObject payload = Json.createReader(new java.io.StringReader(payloadJson)).readObject();

            long exp = payload.getJsonNumber("exp").longValue();
            return Instant.now().getEpochSecond() < exp;
        } catch (Exception e) {
            return false;
        }
    }

    public long getExpirySeconds() {
        return expirySeconds;
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(
                    secretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] signature = mac.doFinal(content.getBytes(StandardCharsets.UTF_8));
            return base64UrlEncode(signature);
        } catch (Exception e) {
            throw new RuntimeException("Failed to sign JWT", e);
        }
    }

    private String base64UrlEncode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private byte[] base64UrlDecode(String data) {
        return Base64.getUrlDecoder().decode(data);
    }

    private boolean constantTimeEquals(String a, String b) {
        if (a.length() != b.length()) {
            return false;
        }
        int result = 0;
        for (int i = 0; i < a.length(); i++) {
            result |= a.charAt(i) ^ b.charAt(i);
        }
        return result == 0;
    }
}
