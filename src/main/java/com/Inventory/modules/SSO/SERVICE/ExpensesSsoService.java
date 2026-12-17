package com.Inventory.modules.SSO.SERVICE;

import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Issues a short-lived, signed sign-in token for the Expenses app.
 * Format: v1.&lt;base64url(payload)&gt;.&lt;base64url(HMAC-SHA256)&gt;
 * Payload: expenses|userId|issuedAtEpochSec|expiresAtEpochSec|nonce
 * Expenses checks the signature, the expiry, and that the nonce was never used before.
 * The token carries only the user id; Expenses re-reads the user and its own branch roles.
 */
@Service
public class ExpensesSsoService {
    public static final int TOKEN_SECONDS = 60;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Base64.Encoder B64 = Base64.getUrlEncoder().withoutPadding();

    private final String expensesUrl;
    private final byte[] secret;

    public ExpensesSsoService(@Value("${EXPENSES_URL:}") String expensesUrl,
                              @Value("${EXPENSES_SSO_SECRET:}") String secret) {
        this.expensesUrl = expensesUrl == null ? "" : expensesUrl.trim().replaceAll("/+$", "");
        this.secret = secret == null ? new byte[0] : secret.trim().getBytes(StandardCharsets.UTF_8);
    }

    /** True when EXPENSES_URL is https (or localhost for development) and the secret is at least 32 characters. */
    public boolean isConfigured() {
        boolean urlOk = expensesUrl.startsWith("https://")
                || expensesUrl.startsWith("http://localhost") || expensesUrl.startsWith("http://127.0.0.1");
        return urlOk && secret.length >= 32;
    }

    /** Where the sign-in form posts to. */
    public String ssoEndpoint() {
        return expensesUrl + "/sso";
    }

    public String issueToken(int userId) {
        if (!isConfigured()) throw new IllegalStateException("Expenses single sign-on is not configured.");
        long now = Instant.now().getEpochSecond();
        byte[] nonceBytes = new byte[24];
        RANDOM.nextBytes(nonceBytes);
        String payload = "expenses|" + userId + "|" + now + "|" + (now + TOKEN_SECONDS) + "|" + B64.encodeToString(nonceBytes);
        String body = "v1." + B64.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        return body + "." + B64.encodeToString(hmac(body));
    }

    private byte[] hmac(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException ex) {
            throw new IllegalStateException("Could not sign the Expenses token.", ex);
        }
    }
}
