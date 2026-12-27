// Verifies session token generation, matching, and rotation.
package org.example.campuseventticketing.security;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doAnswer;

/** Tests CSRF token lifecycle using an in-memory mock HTTP session. */
class CsrfTokenManagerTest {
    private CsrfTokenManager manager;
    private HttpSession session;
    private Map<String, Object> attributes;

    /** Creates a session mock that retains attributes for each test. */
    @BeforeEach
    void setUp() {
        manager = new CsrfTokenManager();
        session = mock(HttpSession.class);
        attributes = new HashMap<>();
        when(session.getAttribute(org.mockito.ArgumentMatchers.anyString()))
                .thenAnswer(invocation -> attributes.get(invocation.getArgument(0)));
        doAnswer(invocation -> {
            attributes.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(session).setAttribute(
                org.mockito.ArgumentMatchers.anyString(), org.mockito.ArgumentMatchers.any());
    }

    /** Creates unpredictable nonblank tokens that validate only for their session. */
    @Test
    void createsAndValidatesSessionToken() {
        String token = manager.ensureToken(session);

        assertTrue(token.length() >= 40);
        assertTrue(manager.isValid(session, token));
        assertFalse(manager.isValid(session, null));
        assertFalse(manager.isValid(session, "wrong-token"));
        assertFalse(manager.isValid(null, token));
    }

    /** Replaces the old token after successful authentication. */
    @Test
    void rotationInvalidatesOldToken() {
        String previous = manager.ensureToken(session);
        String current = manager.rotateToken(session);

        assertNotEquals(previous, current);
        assertFalse(manager.isValid(session, previous));
        assertTrue(manager.isValid(session, current));
    }
}
