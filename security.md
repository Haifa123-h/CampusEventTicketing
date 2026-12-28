# Security plan

This document records the session and database security controls implemented for the walking skeleton and the production checks still required.

- Store passwords only as BCrypt hashes with an appropriate work factor; never log or return passwords or hashes.
- Authenticate through `UserService`; the serializable session principal stores only the user ID, username, and role. The web filter enforces role routes, while future ownership and event capacity checks belong in services.
- Use container-managed session cookies with `HttpOnly`, `Secure` in HTTPS deployments, and an appropriate `SameSite` policy. Invalidate sessions on logout and after authentication changes.
- Protect every browser POST with a per-session CSRF token. Do not rely on CORS or SameSite alone as the CSRF control.
- Keep database credentials out of source control and inject them through WildFly credential references or environment configuration.
- The PostgreSQL profile disables development seeding and validates the pre-created schema without changing it. See `docs/production-postgresql.md` for the one-time schema and test-admin procedures.
