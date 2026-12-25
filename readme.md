# Spring PetClinic · Local reception demo

Walk through owner lookup, pet details and visit history using the sample data included with Spring PetClinic. The default H2 database runs in memory. A restart resets the demonstration.

## Start with the sample database

Use JDK 11 and Maven 3.9 from this directory. This edition still relies on Spring Boot 2.4.1, the original Java 8 source baseline and a legacy web asset pipeline. Keep it on loopback with fictional data. An upgrade of the persistence, validation and web layers is required before any real use.

```sh
mvn verify
java -jar target/spring-petclinic-2.4.0.BUILD-SNAPSHOT.jar
```

Open [the local clinic](http://localhost:8080/). If port 8080 is occupied, append `--server.port=8081` and use port 8081 in the browser. Ctrl+C ends the session.

## Three-minute walkthrough

| Step | What to check |
| --- | --- |
| Select **Find an owner** and search for `Franklin` | George Franklin and Leo the cat appear. |
| Select **Add Visit** under Leo | Leave the description blank and submit. The form should ask for a description. |
| Enter `Fictional checkup` and submit again | The new entry appears under Leo with its date. |
| Search for `Davis` | Two owners share the name. Open the intended record before editing. |
| Search for `NoSuchOwner` | The search page offers another attempt. |

The **Veterinarians** page lists the seeded clinicians and specialties. Try the visit form with only the keyboard. Labels should focus the corresponding fields.

## Design and checks

- [Owner lookup](src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java) handles zero, one or multiple records. Missing owner details return HTTP 404.
- [Pet edits](src/main/java/org/springframework/samples/petclinic/owner/PetController.java) and [visit creation](src/main/java/org/springframework/samples/petclinic/owner/VisitController.java) load the animal with both identifiers from the URL. Editable fields are restricted. This protects record consistency. The demo has no user authentication.
- [Configuration](src/main/resources/application.properties) binds to loopback and exposes only the health endpoint through Actuator. The H2 console and detailed error responses are disabled.
- `mvn test` runs MVC, validation and repository tests. `mvn verify` includes formatting, Checkstyle, JaCoCo and PMD error-prone and security rules for production and test sources. See `target/surefire-reports/` for test failures and `target/site/jacoco/` for coverage.
- [GitHub Actions](.github/workflows/monthly-security.yml) runs workflow lint, Compose validation and Maven verification for pull requests and pushes to `main`. Gitleaks, Semgrep and Trivy run on the scheduled review. Dependabot handles dependency proposals.

## Optional isolated MySQL exercise

Use a fresh disposable instance only. Existing MySQL data directories require a separate backup and migration plan. Compose publishes MySQL 8.4 on loopback port 3306. Choose different temporary values for `MYSQL_PASS` and `MYSQL_ROOT_PASSWORD` outside version control. Never paste their values into issues or CI logs.

```sh
export MYSQL_PASS="$(openssl rand -hex 24)"
export MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
docker compose config --quiet
docker compose up -d --wait
# Store the root password privately before unsetting it.
unset MYSQL_ROOT_PASSWORD
MYSQL_INIT=always java -jar target/spring-petclinic-2.4.0.BUILD-SNAPSHOT.jar --spring.profiles.active=mysql
```

Use `MYSQL_INIT=always` only for the initial schema and sample data in an empty demonstration database. Subsequent starts default to no initialization. Keep both credentials privately available for managing that disposable instance. The [MySQL profile](src/main/resources/application-mysql.properties) also recognizes `MYSQL_USER` and `MYSQL_URL`. The H2 walkthrough does not require Docker.

## Origin and license

This fork derives from [Spring PetClinic](https://github.com/spring-projects/spring-petclinic). The sample is released under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0). Retain the original copyright notices when redistributing changes.
