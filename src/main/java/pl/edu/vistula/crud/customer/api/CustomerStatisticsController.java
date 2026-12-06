package pl.edu.vistula.crud.customer.api;

import java.util.Map;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.edu.vistula.crud.customer.repository.CustomerRepository;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customer Statistics")
public class CustomerStatisticsController {

    private final CustomerRepository repository;

    public CustomerStatisticsController(CustomerRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get total customer count")
    public Map<String, Object> getStatistics() {
        return Map.of(
            "totalCustomers", repository.count(),
            "contributorStudentId", "70209"
        );
    }
}
