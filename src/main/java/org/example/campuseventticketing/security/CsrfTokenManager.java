// Creates and validates per-session CSRF tokens for browser POST requests.
package org.example.campuseventticketing.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.servlet.http.HttpSession;

/** Manages unpredictable CSRF tokens without storing client-specific state. */
@ApplicationScoped
public class CsrfTokenManager {
    private static final String SESSION_ATTRIBUTE = CsrfTokenManager.class.getName() + ".token";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /** Creates a token manager for container-managed use. */
    public CsrfTokenManager() {
        // The manager has no per-client state; tokens live in HttpSession.
    }

    /** Returns the existing session token or creates one when absent.
     * @param session the current HTTP session
     * @return the session's CSRF token
     */
    public String ensureToken(HttpSession session) {
        Object existingToken = session.getAttribute(SESSION_ATTRIBUTE);
        if (existingToken instanceof String token && !token.isBlank()) {
            return token;
        }
        return rotateToken(session);
    }

    /** Replaces the session token with a fresh unpredictable value.
     * @param session the current HTTP session
     * @return the new CSRF token
     */
    public String rotateToken(HttpSession session) {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        session.setAttribute(SESSION_ATTRIBUTE, token);
        return token;
    }

    /** Compares a submitted token to the token stored in the session.
     * @param session the current HTTP session, if one exists
     * @param submittedToken the token submitted with the request
     * @return {@code true} only when both non-empty tokens match
     */
    public boolean isValid(HttpSession session, String submittedToken) {
        if (session == null || submittedToken == null || submittedToken.isBlank()) {
            return false;
        }
        Object expected = session.getAttribute(SESSION_ATTRIBUTE);
        if (!(expected instanceof String expectedToken) || expectedToken.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                expectedToken.getBytes(StandardCharsets.UTF_8),
                submittedToken.getBytes(StandardCharsets.UTF_8));
    }
}
