package pl.edu.vistula.crud.customer.support;

import org.springframework.stereotype.Component;
import pl.edu.vistula.crud.customer.api.request.CustomerRequest;
import pl.edu.vistula.crud.customer.api.response.CustomerResponse;
import pl.edu.vistula.crud.customer.domain.Customer;

@Component
public class CustomerMapper {

    public Customer toCustomer(CustomerRequest request) {
        return new Customer(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                request.getEmail().trim()
        );
    }

    public Customer updateCustomer(Customer customer, CustomerRequest request) {
        customer.setFirstName(request.getFirstName().trim());
        customer.setLastName(request.getLastName().trim());
        customer.setEmail(request.getEmail().trim());
        return customer;
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail()
        );
    }
}
