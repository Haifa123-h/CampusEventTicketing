# PostgreSQL deployment and one-time test administrator

This procedure uses the PostgreSQL profile with WildFly's JTA datasource `java:jboss/datasources/CampusEventDS`. It does not put credentials, a password, or a BCrypt hash in the repository.

## Server prerequisites

1. Provision a dedicated PostgreSQL database and a least-privilege role that can use its schema and perform the application reads and writes. Choose the host, port, database, and role for the target environment.
2. Install or register the PostgreSQL JDBC driver with WildFly. The production Maven profile already supplies PostgreSQL JDBC 42.7.5 to the WAR; WildFly's datasource still needs a registered driver. Keep the driver version aligned with that profile.
3. Configure `CampusEventDS` in WildFly with the database URL and role. Store the credential using a WildFly credential reference or inject it from the server environment. Do not place the password in `standalone.xml`, this repository, or command history.
4. Take a backup before touching a database that has any existing data. Apply the SQL script below only to a new database. The script uses `CREATE TABLE` without `DROP`, `ALTER`, or `IF NOT EXISTS`, so a pre-existing table stops the operation for review.

## Create the initial schema

Run this from the repository root after connecting to the intended database. `psql -W` prompts for the database password rather than putting it in the command line:

```powershell
psql -W -h <host> -p <port> -U <application-role> -d <database> -v ON_ERROR_STOP=1 -f src/main/resources/db/postgresql/schema.sql
```

The PostgreSQL WAR uses `hibernate.hbm2ddl.auto=validate`. Hibernate checks the existing mapping at deployment and does not create, drop, or update production tables.

## Create one test administrator

First build the PostgreSQL profile so the already-approved jBCrypt and JDBC jars are available under the exploded WAR:

```powershell
mvn -B -Pproduction-postgresql package
jshell --class-path "target\campus-event-ticketing\WEB-INF\lib\jbcrypt-0.4.jar;target\campus-event-ticketing\WEB-INF\lib\postgresql-42.7.5.jar"
```

In the interactive JShell, enter this snippet. It prompts without echoing the password, computes the BCrypt hash in memory, inserts it using a prepared statement, and prints only the affected row count. Set `CAMPUS_PG_JDBC_URL`, `CAMPUS_PG_USER`, and `CAMPUS_PG_PASSWORD` in the local process environment using the approved secret store first. Do not put their values in the command line or Git.

```java
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Arrays;
import org.mindrot.jbcrypt.BCrypt;
void createM1TestAdmin() throws Exception {
    var console = System.console();
    if (console == null) throw new IllegalStateException("Run JShell in a terminal");
    char[] entered = console.readPassword("Temporary test-admin password: ");
    String hash = BCrypt.hashpw(new String(entered), BCrypt.gensalt(12));
    Arrays.fill(entered, '\0');
    try (var connection = DriverManager.getConnection(
            System.getenv("CAMPUS_PG_JDBC_URL"),
            System.getenv("CAMPUS_PG_USER"),
            System.getenv("CAMPUS_PG_PASSWORD"));
         var statement = connection.prepareStatement(
            "INSERT INTO users (username, email, password_hash, role, active) VALUES (?, ?, ?, ?, ?)")) {
        statement.setString(1, "m1-test-admin");
        statement.setString(2, "m1-test-admin@example.invalid");
        statement.setString(3, hash);
        statement.setString(4, "ADMIN");
        statement.setBoolean(5, true);
        System.out.println("Inserted rows: " + statement.executeUpdate());
    }
}
createM1TestAdmin();
```

Exit JShell after the insert. Keep the temporary password only in your password manager; do not paste it into source, logs, SQL files, or this document. Remove the test administrator when verification is complete using a reviewed, parameterized administrative operation.
