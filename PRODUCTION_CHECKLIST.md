# Production checklist

- [ ] Set up PostgreSQL and provision the application database and least-privilege account.
- [ ] Configure the WildFly datasource at `java:jboss/datasources/CampusEventDS`; keep credentials outside the repository.
- [ ] Build with `mvn -B clean verify -Pproduction-postgresql`.
- [ ] Confirm the deployment uses the PostgreSQL datasource and the server-managed Jakarta EE APIs.
- [ ] Set HTTPS, secure session cookies, CSRF protection, and production logging levels.
- [ ] Review backup, restore, migration, monitoring, and rollback procedures.
- [ ] Deploy to WildFly 42.0.1.Final with Java 21 and verify health and HTTP behavior.
