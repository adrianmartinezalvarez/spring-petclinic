# Spring PetClinic · Local reception demo

Walk through owner lookup, pet details and visit history using the sample data included with Spring PetClinic. The default H2 database runs in memory. A restart resets the demonstration.

## Start with the sample database

Use JDK 21 and Maven 3.9+ from this directory. Spring Boot 4.2.1 supplies MVC, Thymeleaf, Jakarta Persistence and Jakarta Validation. The browser uses local CSS without third-party scripts. Keep the sample on loopback with fictional data.

```sh
mvn verify
java -jar target/spring-petclinic-4.2.1-SNAPSHOT.jar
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

## Record a visit in Chrome

With Chrome installed, run the [Selenium walkthrough](src/test/java/org/springframework/samples/petclinic/BrowserTourIT.java) from the repository root.

```sh
mvn -Dtest=BrowserTourIT -Ddemo.visible=true test
```

The test starts a separate loopback server on a temporary port and opens a fresh Chrome session. Find Franklin, verify Leo’s owner, correct a blank visit and confirm the saved entry on the owner page. It pauses for two seconds at each checkpoint in visible mode and closes the browser afterward. The test switches from a desktop window to a narrow window and checks for page overflow.

`mvn verify` runs the same checks headlessly with Maven Failsafe. Results appear under `target/failsafe-reports/`. For the first run, install a matching ChromeDriver on your PATH or allow Selenium Manager to fetch one. Use `mvn test` for the browser-free unit and MVC suite.

## Design and checks

- [Owner lookup](src/main/java/org/springframework/samples/petclinic/owner/OwnerController.java) handles zero, one or multiple records. Missing owner details return HTTP 404.
- Owner and pet names accept up to 30 characters. The address limit is 255 and the city limit is 80. Enter only digits for telephone numbers. Leading zeroes are preserved. The form accepts up to 10 significant digits within the 20-character column.
- [Pet edits](src/main/java/org/springframework/samples/petclinic/owner/PetController.java) and [visit creation](src/main/java/org/springframework/samples/petclinic/owner/VisitController.java) load the animal with both identifiers from the URL. Editable fields are restricted. This protects record consistency. The demo has no user authentication.
- [Configuration](src/main/resources/application.properties) binds to loopback and exposes only the health endpoint through Actuator. The H2 console and detailed error responses are disabled.
- `mvn test` runs MVC, validation and repository tests. `mvn verify` includes formatting, Checkstyle, JaCoCo and PMD error-prone and security rules for production and test sources. See `target/surefire-reports/` for test failures and `target/site/jacoco/` for coverage.
- [GitHub Actions](.github/workflows/monthly-security.yml) runs workflow lint, Stylelint, template parsing, Compose validation and Maven verification for pull requests and pushes to `main`. Gitleaks, Semgrep and Trivy run on the scheduled review. Dependabot handles dependency proposals.

## Optional isolated MySQL exercise

Use a fresh disposable instance only. Existing MySQL data directories require a separate backup and migration plan. Compose publishes MySQL 8.4 on loopback port 3306. Choose different temporary values for `MYSQL_PASS` and `MYSQL_ROOT_PASSWORD` outside version control. Never paste their values into issues or CI logs.

```sh
export MYSQL_PASS="$(openssl rand -hex 24)"
export MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
docker compose config --quiet
docker compose up -d --wait
# Store the root password privately before unsetting it.
unset MYSQL_ROOT_PASSWORD
MYSQL_INIT=always java -jar target/spring-petclinic-4.2.1-SNAPSHOT.jar --spring.profiles.active=mysql
```

Use `MYSQL_INIT=always` only for the initial schema and sample data in an empty demonstration database. Subsequent starts default to no initialization. Keep both credentials privately available for managing that disposable instance. The [MySQL profile](src/main/resources/application-mysql.properties) also recognizes `MYSQL_USER` and `MYSQL_URL`. The H2 walkthrough does not require Docker.

## Platform migration

- The JPA entities and form validators use Jakarta APIs. JCache keeps its standard `javax.cache` package. The vet list remains cached and available as HTML and JSON.
- New H2 identities start at 100, above the fixed fixture identifiers. This applies only to a fresh in-memory sample. The optional MySQL profile retains its existing schema and requires explicit initialization.
- The local stylesheet replaces runtime WebJars and the legacy LESS build. The earlier LESS and WRO source files are retained as historical references. Edit `src/main/resources/static/resources/css/petclinic.css` for the active UI.
- Use a new H2 session when moving between release branches. Do not migrate a live database with the demo seed files. To roll back the application, restore the previous release and its matching JDK.

## Origin and license

This fork derives from [Spring PetClinic](https://github.com/spring-projects/spring-petclinic). The sample is released under the [Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0). Retain the original copyright notices when redistributing changes.

## Check the packaged libraries

After a clean build, run `bash scripts/check-runtime.sh target` with Trivy 0.77.0 and jq installed. The [script](scripts/check-runtime.sh) copies one executable JAR to a temporary directory and checks its nested Spring Boot libraries. It fails on an incomplete scan, missing package evidence or any fixable high or critical finding. If several versions are present, clean the output and build again.

CI verifies the scanner download against its SHA-256 digest and runs the same check after the tests. Only counts are printed. A successful run covers recognized packages in the executable at scan time. Test tools and build plugins are outside this artifact check.
