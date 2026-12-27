# Campus Event Ticketing

Academic project skeleton for campus event discovery and ticket booking. No business features are implemented yet.

## Stack

Java 21, Jakarta EE 11, Maven WAR, WildFly 42.0.1.Final, Jakarta Servlets/JSP/JSTL/EL, EJB/CDI, JPA, JAX-RS, BCrypt, H2 development/test support, PostgreSQL production profile, JUnit 5, and Mockito.

The package namespace is `org.example.campuseventticketing`; `org.example` is a reserved example namespace, not a claim to own a real domain.

## Prerequisites

- JDK 21
- Maven 3.9 or later
- WildFly 42.0.1.Final for deployment

## Build

Run `mvn -B clean verify`. The WAR is written to `target/campus-event-ticketing.war`. Integration tests use the `it` profile (`mvn -B verify -Pit`) and are not required for normal packaging.

The default JPA datasource is WildFly's `java:jboss/datasources/ExampleDS`. For production, configure a PostgreSQL server datasource named `java:jboss/datasources/CampusEventDS`, provide its credentials outside source control, and build with the `production-postgresql` Maven profile. That profile selects the datasource JNDI name and includes the PostgreSQL JDBC driver.

## Deploy

Copy the generated WAR to WildFly's deployment directory or deploy it through the WildFly management interface. Configure the production datasource before deployment. HTTP and deployment verification belongs to a separate milestone; this skeleton does not claim it has passed.
