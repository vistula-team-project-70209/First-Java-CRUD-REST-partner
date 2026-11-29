package pl.edu.vistula.crud.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import pl.edu.vistula.crud.customer.domain.Customer;
import pl.edu.vistula.crud.customer.repository.CustomerRepository;

@Configuration
public class DataInitializer {

    @Bean
    ApplicationRunner seedSampleCustomers(CustomerRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Customer("John", "Doe", "john.doe@example.com"));
                repository.save(new Customer("Anna", "Kowalska", "anna.kowalska@vistula.edu.pl"));
                repository.save(new Customer("Yasir", "Uddin", "yasir.uddin@vistula.edu.pl"));
            }
        };
    }
}
