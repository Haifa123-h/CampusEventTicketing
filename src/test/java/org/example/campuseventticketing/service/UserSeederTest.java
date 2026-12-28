// Verifies development seeding idempotency and production exclusion.
package org.example.campuseventticketing.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.example.campuseventticketing.model.UserRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

/** Tests the development user seeder without starting the EJB container. */
class UserSeederTest {
    /** Creates one user per role and does not duplicate them on a second run. */
    @Test
    void seedingIsIdempotent() {
        Map<String, UserRole> savedUsers = new HashMap<>();
        UserService userService = mock(UserService.class);
        when(userService.userExists(anyString()))
                .thenAnswer(invocation -> savedUsers.containsKey(invocation.getArgument(0)));
        doAnswer(invocation -> {
            savedUsers.put(invocation.getArgument(0), invocation.getArgument(3));
            return null;
        }).when(userService).createUser(anyString(), anyString(), anyString(), any(UserRole.class));

        UserSeeder userSeeder = new UserSeeder();
        DevelopmentSeedConfiguration configuration = developmentConfiguration();
        userSeeder.seedIfEnabled(userService, configuration, () -> "temporary-test-password");
        userSeeder.seedIfEnabled(userService, configuration, () -> "unused-test-password");

        assertEquals(4, savedUsers.size());
        assertTrue(savedUsers.containsValue(UserRole.STUDENT));
        assertTrue(savedUsers.containsValue(UserRole.ORGANISER));
        assertTrue(savedUsers.containsValue(UserRole.ADMIN));
        verify(userService, times(4)).createUser(
                anyString(), anyString(), anyString(), any(UserRole.class));
        verify(userService, times(8)).userExists(anyString());
    }

    /** Confirms a PostgreSQL production profile cannot trigger seeding. */
    @Test
    void productionConfigurationDoesNotSeed() {
        UserService userService = mock(UserService.class);
        UserSeeder userSeeder = new UserSeeder();

        userSeeder.seedIfEnabled(
                userService, productionConfiguration(), () -> "unused-test-password");

        verifyNoInteractions(userService);
    }

    /** Reuses an explicitly configured development password for each seeded role. */
    @Test
    void configuredDevelopmentPasswordIsPassedToService() {
        UserService userService = mock(UserService.class);
        UserSeeder userSeeder = new UserSeeder();
        String configuredPassword = "test-only-environment-value";

        userSeeder.seedIfEnabled(
                userService, developmentConfiguration(), UserSeeder.passwordSupplier(configuredPassword));

        verify(userService, times(4)).createUser(
                anyString(), anyString(), eq(configuredPassword), any(UserRole.class));
    }

    /** Supplies a random nonblank value when no environment password is configured. */
    @Test
    void unsetDevelopmentPasswordUsesRandomValue() {
        String first = UserSeeder.passwordSupplier(null).get();
        String second = UserSeeder.passwordSupplier(" ").get();

        assertTrue(!first.isBlank());
        assertTrue(!second.isBlank());
        assertTrue(!first.equals(second));
    }

    /** Creates the explicit H2 development profile properties for a test.
     * @return the H2 development configuration
     */
    private DevelopmentSeedConfiguration developmentConfiguration() {
        Properties properties = new Properties();
        properties.setProperty("campusevent.datasource", "java:jboss/datasources/ExampleDS");
        properties.setProperty("campusevent.database.kind", "h2");
        properties.setProperty("campusevent.seed.enabled", "true");
        properties.setProperty("campusevent.schema.generation", "drop-and-create");
        properties.setProperty(
                "campusevent.schema.action.property", "jakarta.persistence.schema-generation.database.action");
        properties.setProperty("campusevent.schema.action", "drop-and-create");
        return DevelopmentSeedConfiguration.fromProperties(properties);
    }

    /** Creates the explicit PostgreSQL production profile properties for a test.
     * @return the PostgreSQL production configuration
     */
    private DevelopmentSeedConfiguration productionConfiguration() {
        Properties properties = new Properties();
        properties.setProperty("campusevent.datasource", "java:jboss/datasources/CampusEventDS");
        properties.setProperty("campusevent.database.kind", "postgresql");
        properties.setProperty("campusevent.seed.enabled", "false");
        properties.setProperty("campusevent.schema.generation", "none");
        properties.setProperty("campusevent.schema.action.property", "hibernate.hbm2ddl.auto");
        properties.setProperty("campusevent.schema.action", "validate");
        return DevelopmentSeedConfiguration.fromProperties(properties);
    }
}
