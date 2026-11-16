package pl.edu.vistula.task2.product.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Positive;

public class UpdateProductRequest extends ProductRequest {
    @Positive(message = "id must be positive")
    @Schema(description = "Optional. If supplied, must match the id in the URL.", example = "1")
    private Long id;

    public UpdateProductRequest() { }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
}
