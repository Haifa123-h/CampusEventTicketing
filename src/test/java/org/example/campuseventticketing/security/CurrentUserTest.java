// Verifies the safe identity kept in a serializable session-scoped bean.
package org.example.campuseventticketing.security;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import org.example.campuseventticketing.dto.UserIdentity;
import org.example.campuseventticketing.model.UserRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests identity storage, serialization, and clearing for {@link CurrentUser}. */
class CurrentUserTest {
    /** Serializes only identity values and clears them at logout.
     * @throws Exception if in-memory serialization fails
     */
    @Test
    void storesSerializableIdentityAndClearsIt() throws Exception {
        CurrentUser currentUser = new CurrentUser();
        currentUser.setIdentity(new UserIdentity(7L, "student-seven", UserRole.STUDENT));

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream output = new ObjectOutputStream(bytes)) {
            output.writeObject(currentUser);
        }
        CurrentUser restored;
        try (ObjectInputStream input = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            restored = (CurrentUser) input.readObject();
        }

        assertTrue(restored.isAuthenticated());
        assertEquals(7L, restored.getId());
        assertEquals("student-seven", restored.getUsername());
        assertEquals(UserRole.STUDENT, restored.getRole());
        restored.clear();
        assertFalse(restored.isAuthenticated());
    }
}
