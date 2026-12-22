# planetarium-tests

Java test automation project for the Planetarium web application. It combines
Maven, JUnit, Cucumber, Selenium, REST Assured, and Mockito to cover repository,
service, API, and browser-level behavior.

## What this project covers

- User, planet, and moon repository behavior
- Service-layer business rules
- REST API endpoints
- Browser workflows using Selenium and the Page Object pattern
- Cucumber scenarios for registration, planets, moons, and security requirements
- Selenium screenshots and HTML/XML Cucumber reports for failed browser tests

## Technology stack

- Java 21
- Maven
- JUnit Platform
- Cucumber 8
- Selenium 4
- REST Assured
- Mockito
- Javalin and SQLite for the Planetarium application
- Google Chrome

## Project structure

```text
src/main/java/       Planetarium application source
src/main/resources/  Web pages, images, and database setup SQL
src/test/java/       JUnit, API, service, repository, and Selenium tests
src/test/resources/  Cucumber feature files and test data
application/         Prebuilt Planetarium JAR and SQLite database
reports/             Generated Cucumber HTML/XML reports and screenshots
```

## Prerequisites

Install:

- Java 21 or a newer JDK
- Maven
- Google Chrome
- ChromeDriver available on `PATH`

ChromeDriver must match the installed Chrome version.

## Start Planetarium

From the repository root, start the bundled application:

```bash
java -jar application/Planetarium.jar
```

The application is available at `http://localhost:8080`. Keep it running while
executing REST API and Selenium tests.

The database can be reset with:

```bash
curl -X POST http://localhost:8080/reset
```

The Selenium hooks also reset the database through this endpoint before browser
tests begin.

## Run the tests

Run all test suites:

```bash
mvn test
```

Run only repository and service tests:

```bash
mvn -Dtest=UnitIntegrationTestSuite test
```

Run only REST API tests:

```bash
mvn -Dtest=APITestSuite test
```

Run only the Cucumber/Selenium browser tests:

```bash
mvn -Dtest=E2ETestSuite test
```

The browser test suite expects Planetarium to be running on port `8080`.

## Test reports

Maven and Cucumber produce results in `reports/`:

- `reports/cucumber-report.html` - HTML browser test report
- `reports/cucumber-report.xml` - JUnit-style Cucumber results
- `reports/screenshots/` - screenshots captured when browser scenarios fail

## Cucumber features

The browser scenarios are defined in
`src/test/resources/features/`:

- `registrationTests.feature` - account and credential validation
- `planetTests.feature` - planet creation, ownership, images, and deletion
- `moonTests.feature` - moon creation, ownership, images, and deletion
- `securityTests.feature` - authentication, authorization, and session behavior
