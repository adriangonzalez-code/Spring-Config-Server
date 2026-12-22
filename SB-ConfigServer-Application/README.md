# Config Server

Config Server centralizes configuration for Spring applications. Inspired by the
centralized configuration approach offered by Spring Cloud, this project provides
its own backend, client connector, and Angular management interface.

Properties are grouped into **scopes**, such as an application or environment,
and stored in PostgreSQL. Creating a scope generates an access key. A client
uses the scope name and key to retrieve its properties from the backend.

The repositories contain:

- **parents**: the Java parent POM and the common Spring Boot, third-party, and
  testing dependency POMs.
- **common-libs**: the error handling, health check, and logging starters.
- **Spring-Config-Server**: this Spring Boot backend, the Spring connector, and
  the Angular UI.

## Prerequisites

- JDK 21 and Maven. Check the JDK Maven actually uses with `mvn -version`.
  Newer JDKs may be incompatible with the configured Lombok version.
- Docker, for the local PostgreSQL example.
- Node.js and npm compatible with Angular 16, for the UI.
- Git access to the repositories below.

## Clone and install

Clone all three repositories into the same directory. The Java parent POM
references the common libraries using relative paths, so keep this layout:

```text
workspace/
  parents/
  common-libs/
  Spring-Config-Server/
```

```bash
mkdir -p workspace
cd workspace
git clone git@github.com:adriangonzalez-code/parents.git
git clone git@github.com:adriangonzalez-code/common-libs.git
git clone https://github.com/adriangonzalez-code/Spring-Config-Server.git
```

From `workspace`, install the parent and its common library modules first:

```bash
mvn -f parents/JavaParent/pom.xml install
```

Then install the remaining dependency POMs and the connector:

```bash
mvn -f parents/SpringBootCommonDependencies/pom.xml install
mvn -f parents/ThirdPartyDependencies/pom.xml install
mvn -f parents/SpringBootTestingDependencies/pom.xml install
mvn -f Spring-Config-Server/SB-ConfigServer-Connector/pom.xml install
```

These commands install artifacts in the local Maven repository. The parent
manages the starter versions through `starter.version`; it must match the
version inherited by the common libraries.

## Start PostgreSQL

For local development, start PostgreSQL with:

```bash
docker run -e POSTGRES_USER=postgres -e POSTGRES_PASSWORD=admin123 -e POSTGRES_DB=configserver -p 5432:5432 -d postgres:latest
```

The password is only an example for local development. Use a named volume if
the database must persist independently of the container, and use appropriate
credentials and a pinned image version outside local development.

## Build and run the backend

The database settings are in
`src/main/resources/properties/common/application.properties`. Spring Boot
does not automatically load this nested directory, so include it explicitly.
The supplied settings connect to the local database above and use port `8080`.

From `workspace`:

```bash
mvn -f Spring-Config-Server/SB-ConfigServer-Application/pom.xml \
  -Dspring.config.additional-location=classpath:/properties/common/ package

mvn -f Spring-Config-Server/SB-ConfigServer-Application/pom.xml \
  -Dspring-boot.run.arguments="--spring.config.additional-location=classpath:/properties/common/" \
  spring-boot:run
```

For a local IDE run configuration, add this VM option to load the common and
local configuration:

```text
-Dspring.config.location=classpath:properties/common/,classpath:properties/local/
```

Once the backend is running, its standard health URL is
`http://localhost:8080/actuator/health`.

The context test needs a configured, reachable database. If it reports that it
cannot determine a suitable driver, check that the additional configuration
location is supplied. Override the datasource credentials, JWT secret, and
Jasypt password for your environment; the checked-in values are not suitable
for production.

## Start the UI

From `workspace`:

```bash
cd Spring-Config-Server/NG-ConfigServer-UI
npm install
npm start
```

Open `http://localhost:4200`. The UI currently targets the backend at
`http://localhost:8080`. Sign in with a provisioned application user, create
a scope, and manage its properties. Property changes and access-key retrieval
require the appropriate role. Keep access keys private.

## Connect a Spring application

Install the connector as described above, then add it to the client project's
POM:

```xml
<dependency>
    <groupId>com.driagon.services</groupId>
    <artifactId>config-server-connector</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

The connector reads `config.url`, `config.scope`, and `config.key` during
environment initialization. Configure them as environment variables before
starting the client:

```bash
export CONFIG_URL=http://localhost:8080/api/driver/properties
export CONFIG_SCOPE=your-scope
export CONFIG_KEY=your-scope-access-key
```

The equivalent Spring configuration in `application.properties` is:

```properties
config.url=http://localhost:8080/api/driver/properties
config.scope=your-scope
config.key=your-scope-access-key
```

Or in `application.yml`:

```yaml
config:
  url: http://localhost:8080/api/driver/properties
  scope: your-scope
  key: your-scope-access-key
```

The server's driver base path is `/api/driver`; the connector needs the full
`/api/driver/properties` URL. Supply these settings early in client startup;
environment variables are available to the early environment post-processor.
Store the access key in a secret manager rather than committing it to the
client repository.

At startup, the connector sends a POST to `config.url` with the
`X-Scope-Name` and `X-Scope-Access-Key` headers and adds returned properties
to the Spring environment. The URL must be reachable from the client (for
example, `localhost` inside a container refers to that container). If the
settings are missing or the request fails, the connector logs the problem and
the client continues without the remote properties.