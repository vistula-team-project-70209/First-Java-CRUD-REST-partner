package pl.edu.vistula.task2.product.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ProductRequest {
    @NotBlank(message = "name must not be blank")
    @Size(max = 255, message = "name must be at most 255 characters")
    @Schema(example = "Laptop")
    private String name;

    public ProductRequest() { }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
