package pl.edu.vistula.task2;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "Product REST API", version = "v1",
        description = "Task 2: create, read, update and delete products stored in H2."))
public class FirstRestApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(FirstRestApiApplication.class, args);
    }
}
