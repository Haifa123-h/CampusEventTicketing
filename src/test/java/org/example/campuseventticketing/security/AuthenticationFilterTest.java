// Verifies authentication route policy without starting a servlet container.
package org.example.campuseventticketing.security;

import org.example.campuseventticketing.model.UserRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests public route and role matching rules in {@link AuthenticationFilter}. */
class AuthenticationFilterTest {
    /** Keeps login, status, and event browsing public. */
    @Test
    void identifiesPublicRoutes() {
        assertTrue(AuthenticationFilter.isPublicPath("/login"));
        assertTrue(AuthenticationFilter.isPublicPath("/status"));
        assertTrue(AuthenticationFilter.isPublicPath("/events"));
        assertTrue(AuthenticationFilter.isPublicPath("/events/12"));
        assertFalse(AuthenticationFilter.isPublicPath("/eventsXYZ"));
        assertFalse(AuthenticationFilter.isPublicPath("/student"));
    }

    /** Maps each role section root and child path to the expected role. */
    @Test
    void mapsRoleSections() {
        assertEquals(UserRole.STUDENT, AuthenticationFilter.requiredRoleForPath("/student"));
        assertEquals(UserRole.STUDENT, AuthenticationFilter.requiredRoleForPath("/student/profile"));
        assertEquals(UserRole.ORGANISER, AuthenticationFilter.requiredRoleForPath("/organiser"));
        assertEquals(UserRole.ADMIN, AuthenticationFilter.requiredRoleForPath("/admin"));
        assertNull(AuthenticationFilter.requiredRoleForPath("/login"));
    }

    /** Allows only an exact role match and rejects missing roles. */
    @Test
    void checksExactRoleMatch() {
        assertTrue(AuthenticationFilter.hasRequiredRole(UserRole.STUDENT, UserRole.STUDENT));
        assertFalse(AuthenticationFilter.hasRequiredRole(UserRole.STUDENT, UserRole.ADMIN));
        assertFalse(AuthenticationFilter.hasRequiredRole(null, UserRole.ADMIN));
    }
}
