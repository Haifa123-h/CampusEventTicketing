// Reads and validates the filtered database and seeding profile properties.
package org.example.campuseventticketing.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/** Describes whether development users may be seeded for the selected build. */
final class DevelopmentSeedConfiguration {
    private static final String CONFIG_RESOURCE = "META-INF/campusevent.properties";
    private static final String H2_DATASOURCE = "java:jboss/datasources/ExampleDS";
    private static final String POSTGRESQL_DATASOURCE = "java:jboss/datasources/CampusEventDS";

    private final String datasource;
    private final String databaseKind;
    private final boolean seedEnabled;
    private final String schemaGeneration;
    private final String schemaActionProperty;
    private final String schemaAction;

    /** Creates a configuration from the supplied property set.
     * @param properties the filtered profile values
     */
    private DevelopmentSeedConfiguration(Properties properties) {
        this.datasource = properties.getProperty("campusevent.datasource", "");
        this.databaseKind = properties.getProperty("campusevent.database.kind", "");
        this.seedEnabled = Boolean.parseBoolean(
                properties.getProperty("campusevent.seed.enabled", "false"));
        this.schemaGeneration = properties.getProperty("campusevent.schema.generation", "");
        this.schemaActionProperty = properties.getProperty("campusevent.schema.action.property", "");
        this.schemaAction = properties.getProperty("campusevent.schema.action", "");
    }

    /** Loads the Maven-filtered database profile configuration from the WAR.
     * @return the parsed deployment configuration
     */
    static DevelopmentSeedConfiguration load() {
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = classLoader.getResourceAsStream(CONFIG_RESOURCE)) {
            if (input == null) {
                throw new IllegalStateException("Database profile configuration is missing");
            }
            Properties properties = new Properties();
            properties.load(input);
            return new DevelopmentSeedConfiguration(properties);
        } catch (IOException exception) {
            throw new IllegalStateException("Database profile configuration could not be read", exception);
        }
    }

    /** Creates a configuration from properties for tests.
     * @param properties the profile values to inspect
     * @return the parsed profile configuration
     */
    static DevelopmentSeedConfiguration fromProperties(Properties properties) {
        return new DevelopmentSeedConfiguration(properties);
    }

    /** Returns whether the build explicitly enables H2 development seeding.
     * @return {@code true} only for the enabled H2 development profile
     */
    boolean isH2DevelopmentSeedingEnabled() {
        return seedEnabled
                && "h2".equals(databaseKind)
                && H2_DATASOURCE.equals(datasource)
                && "drop-and-create".equals(schemaGeneration)
                && "jakarta.persistence.schema-generation.database.action".equals(schemaActionProperty)
                && "drop-and-create".equals(schemaAction);
    }

    /** Returns whether the configuration identifies PostgreSQL production safely.
     * @return {@code true} only for the disabled PostgreSQL production profile
     */
    boolean isPostgresqlProduction() {
        return !seedEnabled
                && "postgresql".equals(databaseKind)
                && POSTGRESQL_DATASOURCE.equals(datasource)
                && "none".equals(schemaGeneration)
                && "hibernate.hbm2ddl.auto".equals(schemaActionProperty)
                && "validate".equals(schemaAction);
    }

    /** Returns the configured datasource name for profile verification.
     * @return the configured JNDI datasource name
     */
    String getDatasource() {
        return datasource;
    }

    /** Returns whether the profile enables development seeding.
     * @return {@code true} when the build property enables seeding
     */
    boolean isSeedEnabled() {
        return seedEnabled;
    }
}
