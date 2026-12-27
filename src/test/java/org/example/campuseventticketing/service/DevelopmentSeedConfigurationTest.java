// Verifies Maven-filtered datasource and seeding profile settings.
package org.example.campuseventticketing.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the profile values packaged into the active build. */
class DevelopmentSeedConfigurationTest {
    /** Confirms the active profile is either H2 development or safe PostgreSQL production. */
    @Test
    void activeBuildHasConsistentDatasourceAndSeedingSettings() {
        DevelopmentSeedConfiguration configuration = DevelopmentSeedConfiguration.load();

        if (configuration.isH2DevelopmentSeedingEnabled()) {
            assertTrue(configuration.isSeedEnabled());
            assertFalse(configuration.isPostgresqlProduction());
        } else {
            assertTrue(configuration.isPostgresqlProduction());
            assertFalse(configuration.isSeedEnabled());
        }
    }
}
