package com.yourapp.oidc;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public final class PkceUtil {
    private static final SecureRandom RNG = new SecureRandom();

    private PkceUtil() {}

    public static String randomUrlSafe(int bytes) {
        byte[] b = new byte[bytes];
        RNG.nextBytes(b);
        return base64UrlNoPad(b);
    }

    // PKCE verifier: typically 32-96 bytes urlsafe; we generate 32 bytes (~43 chars)
    public static String generateCodeVerifier() {
        return randomUrlSafe(32);
    }

    public static String generateState() {
        return randomUrlSafe(16);
    }

    public static String codeChallengeS256(String verifier) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] digest = sha256.digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return base64UrlNoPad(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to compute PKCE challenge", e);
        }
    }

    private static String base64UrlNoPad(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
