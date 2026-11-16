# Task 1 — Spring Boot MVC

Implementation of Task 1 (slides 3–12) from **Two Projects Java and Spring Framework apps.pdf**.

## Requirements and setup

- Java 21 or later (the project targets Java 21).
- Internet access on the first build to download Maven and dependencies.
- Maven is supplied through `mvnw` / `mvnw.cmd`; a separate installation is unnecessary.

Dependencies are cached in this project's ignored `.maven-cache` directory through `.mvn/maven.config`.

The project uses Java 21, Spring Boot 4.1.2, Spring Web MVC, Thymeleaf, and Maven. Lombok is included in the dependencies as required by the assignment.

From this directory on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS/Linux:

```sh
sh mvnw spring-boot:run
```

Open <http://localhost:8080/greeting>. Stop the application with Ctrl+C.
Alternatively, open `pom.xml` as a Maven project in IntelliJ, reload Maven dependencies, and run `Task1Application`.

## Use cases

- GET; URL: `http://localhost:8080/`; Expected response: 200, plain text: `Hello Vistula, in my first Spring controller.`
- GET; URL: `http://localhost:8080/greeting`; Expected response: 200, HTML displaying `Hello, World!` and the Vistula image
- GET; URL: `http://localhost:8080/greeting?name=Vistula`; Expected response: 200, HTML displaying `Hello, Vistula!`
- GET; URL: `http://localhost:8080/greeting?name=Wisdom`; Expected response: 200, HTML displaying `Hello, Wisdom!`
- GET; URL: `http://localhost:8080/greeting?name=`; Expected response: 200, HTML displaying the default `Hello, World!`
- GET; URL: `http://localhost:8080/images/vistula.png`; Expected response: 200, PNG image
- GET; URL: `http://localhost:8080/css/style.css`; Expected response: 200, page styles

The greeting form sends a GET request with the `name` query parameter. Names containing spaces or Unicode are supported through URL encoding. Thymeleaf escapes names before inserting them into HTML.

In Postman, select GET, enter each URL, and press Send. Check status 200, the Content-Type header, and the response body. For a custom name, add a `name` query parameter in the Params tab. This MVC application does not need Swagger or a database; those belong to Task 2.

```powershell
curl.exe -i http://localhost:8080/
curl.exe -i "http://localhost:8080/greeting?name=Vistula"
```

## How it works

1. `Task1Application` uses `@SpringBootApplication` to configure Spring Boot and discover the controller in its subpackage. `SpringApplication.run` starts the application and embedded HTTP server.
2. `HelloController` uses `@Controller` so its methods can return view names. `@GetMapping` maps each method to a GET URL.
3. `hello()` explicitly uses `@ResponseBody`: Spring writes its returned String directly into the response rather than searching for an HTML template.
4. `greeting()` uses `@RequestParam` to read `name`, defaulting to `World`. `Model` carries this value into the view. Returning `"greeting"` resolves `src/main/resources/templates/greeting.html`.
5. The template's `th:text` produces the greeting with HTML escaping. `th:src`, `th:href`, and `th:action` generate resource and form URLs. Files in `static` are served directly.

The Vistula logo in `static/images/vistula.png` is extracted from the supplied assignment PDF for this coursework.

## Verification

```powershell
.\mvnw.cmd verify
```

The HTTP integration tests start a real server on an available port and check the plain-text response, default/custom/empty names, HTML escaping, and image/CSS delivery. Maven also checks that the application context loads and packages an executable JAR:

```powershell
java -jar target/task1-0.0.1-SNAPSHOT.jar
```

`.gitignore` excludes build output, local dependency caches, logs, and IDE metadata.

## Screenshots

Screenshots captured during the browser demonstration.

Plain-text controller response:

![Plain-text controller response](docs/screenshots/manual/plain-text.png)

Greeting with name=World:

![Greeting with name=World](docs/screenshots/manual/greeting-world.png)

Greeting with name=Vistula:

![Greeting with name=Vistula](docs/screenshots/manual/greeting-vistula.png)

Greeting with name=Forzan:

![Greeting with name=Forzan](docs/screenshots/manual/greeting-forzan.png)

Greeting with name=Wisdom:

![Greeting with name=Wisdom](docs/screenshots/manual/greeting-wisdom.png)
