package pl.edu.vistula.crud.customer.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.crud.customer.api.request.CustomerRequest;
import pl.edu.vistula.crud.customer.api.request.UpdateCustomerRequest;
import pl.edu.vistula.crud.customer.api.response.CustomerResponse;
import pl.edu.vistula.crud.customer.domain.Customer;
import pl.edu.vistula.crud.customer.repository.CustomerRepository;
import pl.edu.vistula.crud.customer.support.CustomerMapper;
import pl.edu.vistula.crud.customer.support.exception.CustomerNotFoundException;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    public CustomerService(CustomerRepository repository, CustomerMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        Customer saved = repository.save(mapper.toCustomer(request));
        return mapper.toResponse(saved);
    }

    public CustomerResponse findById(Long id) {
        return mapper.toResponse(findEntity(id));
    }

    public List<CustomerResponse> findAll(String name) {
        List<Customer> customers = (name == null || name.isBlank())
                ? repository.findAll(Sort.by("id"))
                : repository.searchByName(name.trim());
        return customers.stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public CustomerResponse update(Long id, UpdateCustomerRequest request) {
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new IllegalArgumentException("Body id must match the id in the URL");
        }
        return updateFields(id, request);
    }

    @Transactional
    public CustomerResponse updateFields(Long id, CustomerRequest request) {
        Customer customer = findEntity(id);
        Customer updated = repository.save(mapper.updateCustomer(customer, request));
        return mapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        findEntity(id);
        repository.deleteById(id);
    }

    public long count() {
        return repository.count();
    }

    private Customer findEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new CustomerNotFoundException(id));
    }
}
