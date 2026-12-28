// Seeds three non-login development accounts during application startup.
package org.example.campuseventticketing.service;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.function.Supplier;
import org.example.campuseventticketing.model.UserRole;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

/** Creates one development user per role only for the H2 development build. */
@Singleton
@Startup
public class UserSeeder {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @EJB
    private UserService userService;

    /** Seeds development users after the application has started. */
    @PostConstruct
    public void seedOnStartup() {
        seedIfEnabled(
                userService,
                DevelopmentSeedConfiguration.load(),
                passwordSupplier(System.getenv("CAMPUS_DEV_PASSWORD")));
    }

    /** Chooses the configured development password or a random password when unset.
     * @param configuredPassword the environment value, if supplied
     * @return a supplier for transient account passwords
     */
    static Supplier<String> passwordSupplier(String configuredPassword) {
        if (configuredPassword == null || configuredPassword.isBlank()) {
            return UserSeeder::newPassword;
        }
        return () -> configuredPassword;
    }

    /** Seeds the role accounts when the selected configuration is safe for H2 development.
     * @param service the service used for existence checks and creation
     * @param configuration the active filtered build configuration
     * @param passwordSupplier supplies transient passwords for new accounts
     */
    void seedIfEnabled(
            UserService service,
            DevelopmentSeedConfiguration configuration,
            Supplier<String> passwordSupplier) {
        if (!configuration.isH2DevelopmentSeedingEnabled()) {
            return;
        }

        seedIfMissing(service, passwordSupplier, "dev-student", "dev-student@example.invalid", UserRole.STUDENT);
        seedIfMissing(
                service,
                passwordSupplier,
                "dev-student-two",
                "dev-student-two@example.invalid",
                UserRole.STUDENT);
        seedIfMissing(
                service,
                passwordSupplier,
                "dev-organiser",
                "dev-organiser@example.invalid",
                UserRole.ORGANISER);
        seedIfMissing(service, passwordSupplier, "dev-admin", "dev-admin@example.invalid", UserRole.ADMIN);
    }

    /** Creates a user only when its username is not already present.
     * @param service the service used for the lookup and insert
     * @param passwordSupplier supplies a transient password when insertion is needed
     * @param username the development username
     * @param email the development email address
     * @param role the role assigned to the account
     */
    private void seedIfMissing(
            UserService service,
            Supplier<String> passwordSupplier,
            String username,
            String email,
            UserRole role) {
        if (!service.userExists(username)) {
            service.createUser(username, email, passwordSupplier.get(), role);
        }
    }

    /** Generates an unlogged, transient password for a development account.
     * @return a fresh random password for immediate hashing
     */
    private static String newPassword() {
        byte[] randomBytes = new byte[32];
        SECURE_RANDOM.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}
