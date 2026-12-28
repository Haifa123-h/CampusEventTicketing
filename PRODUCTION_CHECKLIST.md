# Production checklist

- [ ] Provision a dedicated PostgreSQL database and least-privilege application role.
- [ ] Install/register the PostgreSQL JDBC driver with WildFly and configure `CampusEventDS` at `java:jboss/datasources/CampusEventDS`; use a server credential reference or environment variables.
- [ ] Apply `src/main/resources/db/postgresql/schema.sql` once to a new database; do not drop, recreate, or update an existing production schema.
- [ ] Set the schema-validation profile to `hibernate.hbm2ddl.auto=validate`; deployment must fail if the schema does not match.
- [ ] Build with `mvn -B clean verify -Pproduction-postgresql`.
- [ ] Confirm the deployment uses the PostgreSQL datasource and the server-managed Jakarta EE APIs.
- [ ] Create any test administrator with the one-time BCrypt/JDBC procedure in `docs/production-postgresql.md`; never commit the password or hash.
- [ ] Set HTTPS, secure session cookies, CSRF protection, and production logging levels.
- [ ] Review backup, restore, migration, monitoring, and rollback procedures.
- [ ] Deploy to WildFly 42.0.1.Final with Java 21 and verify health and HTTP behavior.
