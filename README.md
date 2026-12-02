# Listings Spring Boot Application

This application serves a React listings search UI and a REST API backed by
`src/main/resources/static/sample_listings.json`.

## Requirements

- Java 21 or newer
- No separate Maven installation is needed; the project includes the Maven
  wrapper.

## Build the executable JAR

From the project root, run:

```powershell
.\mvnw.cmd clean package
```

The command runs the tests and creates the executable uberjar at:

```text
target/demo-0.0.1-SNAPSHOT.jar
```

On macOS or Linux, use `./mvnw clean package`.

## Run locally

From the project root, run:

```powershell
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

The application starts on port 8080 by default. Open
<http://localhost:8080/> for the listings UI.

The listing API is available at <http://localhost:8080/api/listings>. Filters
are optional query parameters: `minPrice`, `maxPrice`, `minBedrooms`, `city`,
and `keyword` (matched against the listing description). For example:

```text
http://localhost:8080/api/listings?minPrice=400000&maxPrice=600000&minBedrooms=2&city=Springfield&keyword=yard
```

Press `Ctrl+C` in the terminal to stop the application.

## Rebuild the UI

The executable JAR includes the frontend files in
`src/main/resources/static`. If you change the React UI, rebuild those assets
before packaging the JAR. See [frontend/README.md](frontend/README.md) for
frontend setup and build instructions.
