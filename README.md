# Java and Spring Framework Projects

Two independent Java applications implementing the tasks in [the assignment PDF](Two%20Projects%20Java%20and%20Spring%20Framework%20apps.pdf).

- Task 1; Purpose: Spring MVC greeting page with Thymeleaf and an image; Default port: 8080; Detailed documentation: [Task 1 README](task1/README.md)
- Task 2; Purpose: Product REST API with Swagger UI, exception handling, and H2/JPA; Default port: 8081; Detailed documentation: [Task 2 README](task2/README.md)

## Requirements

- JDK 21 or later, with `java` available in your terminal.
- Internet access for the first build to download Maven and dependencies.
- Optional: IntelliJ IDEA and Postman for running and demonstrating the applications.

Both projects include Maven Wrapper scripts, so a separate Maven installation is unnecessary. Dependencies are stored in each project's ignored `.maven-cache` directory.

## Start the applications

Run these commands from the repository root in **separate PowerShell terminals**.

Task 1:

```powershell
cd task1
.\mvnw.cmd spring-boot:run
```

Task 2:

```powershell
cd task2
.\mvnw.cmd spring-boot:run
```

On macOS/Linux, replace `.\mvnw.cmd` with `sh mvnw`. In IntelliJ, import each project's `pom.xml`, reload Maven dependencies, and run `Task1Application` or `FirstRestApiApplication`. Stop a terminal-launched application with Ctrl+C.

- Task 1 plain-text response; URL: <http://localhost:8080/>
- Task 1 default greeting; URL: <http://localhost:8080/greeting>
- Task 1 custom greeting; URL: <http://localhost:8080/greeting?name=Vistula>
- Task 2 Swagger UI; URL: <http://localhost:8081/swagger-ui/index.html>
- Task 2 OpenAPI JSON; URL: <http://localhost:8081/v3/api-docs>
- Task 2 product list; URL: <http://localhost:8081/api/v1/products>
- Task 2 H2 Console; URL: <http://localhost:8081/console>

Task 2 uses port 8081 so both applications can run together. To use the PDF's port 8080 instead, stop Task 1 and override Task 2's port as described in its README.

## Task 1: Spring MVC greeting

The controller demonstrates two response types:

- GET; Path: `/`; Result: 200, plain text returned through `@ResponseBody`
- GET; Path: `/greeting`; Result: 200, Thymeleaf HTML displaying `Hello, World!`
- GET; Path: `/greeting?name=Vistula`; Result: 200, HTML displaying `Hello, Vistula!`
- GET; Path: `/greeting?name=`; Result: 200, HTML using the default name `World`
- GET; Path: `/images/vistula.png`; Result: 200, Vistula logo image
- GET; Path: `/css/style.css`; Result: 200, page stylesheet

The greeting form submits the name as a GET query parameter. The controller adds it to the model, and Thymeleaf renders the page with HTML escaping. The image is extracted from the supplied assignment PDF.

![Task 1 custom greeting](task1/docs/screenshots/manual/greeting-vistula.png)

See the [Task 1 documentation](task1/README.md) for the code explanation, HTTP examples, and additional screenshots.

## Task 2: Product REST API

Base URL: `http://localhost:8081`. Send JSON bodies with `Content-Type: application/json`.

- POST; Path: `/api/v1/products`; Example body: `{"name":"Laptop"}`; Success status: 201 Created
- GET; Path: `/api/v1/products/{id}`; Example body: None; Success status: 200 OK
- GET; Path: `/api/v1/products`; Example body: None; Success status: 200 OK
- PUT; Path: `/api/v1/products/{id}`; Example body: `{"name":"Gaming laptop"}`; Success status: 200 OK
- DELETE; Path: `/api/v1/products/{id}`; Example body: None; Success status: 204 No Content

POST returns a generated ID, the product name, and a Location header. Use that returned ID for later requests. PUT preserves the ID and returns the updated product. GET all returns an empty list when no products exist.

Missing products return **404** with a descriptive JSON message. Invalid names, malformed JSON, invalid URL IDs, and conflicting update IDs return **400**. Names must contain a non-whitespace character and be at most 255 characters long.

Example product response:

```json
{
  "id": 1,
  "name": "Laptop"
}
```

Example missing-product response:

```json
{
  "message": "Product with 999999 not found"
}
```

![Task 2 Swagger UI](task2/docs/screenshots/manual/swagger-overview.png)

### Demonstrate the API

1. Open Swagger UI and expand **Products**.
2. Execute POST with a product name and copy the generated ID.
3. Execute GET by ID and GET all to view the product.
4. Execute PUT to change its name, then GET again to confirm the change.
5. Inspect the row in H2 Console using the query below.
6. Execute DELETE, verify 204, and rerun the query to confirm removal.
7. Repeat GET, PUT, or DELETE with the removed ID to demonstrate 404. Submit a blank name to demonstrate 400 validation.

For Postman, import the [12-request collection](task2/docs/Product%20API.postman_collection.json) and run its requests in order. It stores the generated product ID automatically and includes response assertions.

### Inspect the database

Open H2 Console and connect with these settings:

- Driver; Value: `org.h2.Driver`
- JDBC URL; Value: `jdbc:h2:mem:testdb`
- Username; Value: `sa`
- Password; Value: Leave empty

```sql
SELECT id, name FROM products ORDER BY id;
SELECT COUNT(*) AS product_count FROM products;
```

The database is in memory and resets when the application restarts. Hibernate logs database queries. More examples are provided in [queries.sql](task2/docs/queries.sql).

![H2 row after updating a product](task2/docs/screenshots/h2-after-update.png)

See the [Task 2 documentation](task2/README.md) for package responsibilities, annotation explanations, error cases, and screenshots showing create, update, and delete effects.

## Build and test

Run each command from the repository root:

```powershell
cd task1
.\mvnw.cmd verify
cd ..\task2
.\mvnw.cmd verify
```

- Task 1; Last verified result: 5 tests passed; Coverage: Text response, greeting rendering, defaults, HTML escaping, static assets, application startup
- Task 2; Last verified result: 7 tests passed; Coverage: CRUD and actual database changes, validation, missing products, lists, OpenAPI, Swagger UI, H2 Console

Integration tests use random HTTP ports. Task 2 tests use a separate in-memory database.

The builds create executable JARs. From the repository root, run either:

```powershell
java -jar task1/target/task1-0.0.1-SNAPSHOT.jar
java -jar task2/target/task2-0.0.1-SNAPSHOT.jar
```

Run them in separate terminals if you want both applications running. If either app is already running, stop its existing process before launching another instance on the same port.

## Repository contents

- `task1/`: MVC application, templates, static files, tests, and screenshots.
- `task2/`: REST API, database configuration, tests, Postman collection, and screenshots.
- Each project includes its own `pom.xml`, Maven Wrapper, and README.

Each project has a `.gitignore` excluding build output, dependency caches, logs, and IDE metadata.
