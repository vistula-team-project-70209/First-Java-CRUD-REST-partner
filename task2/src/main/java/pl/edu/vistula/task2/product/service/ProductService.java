package pl.edu.vistula.task2.product.service;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.edu.vistula.task2.product.api.request.ProductRequest;
import pl.edu.vistula.task2.product.api.request.UpdateProductRequest;
import pl.edu.vistula.task2.product.api.response.ProductResponse;
import pl.edu.vistula.task2.product.domain.Product;
import pl.edu.vistula.task2.product.repository.ProductRepository;
import pl.edu.vistula.task2.product.support.ProductExceptionSupplier;
import pl.edu.vistula.task2.product.support.ProductMapper;

@Service
@Transactional(readOnly = true)
public class ProductService {
    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        return mapper.toProductResponse(repository.save(mapper.toProduct(request)));
    }

    public ProductResponse find(Long id) {
        return mapper.toProductResponse(findProduct(id));
    }

    public List<ProductResponse> findAll() {
        return repository.findAll(Sort.by("id")).stream().map(mapper::toProductResponse).toList();
    }

    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request) {
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new IllegalArgumentException("Body id must match the id in the URL");
        }
        Product product = findProduct(id);
        return mapper.toProductResponse(repository.save(mapper.toProduct(product, request)));
    }

    @Transactional
    public void delete(Long id) {
        findProduct(id);
        repository.deleteById(id);
    }

    private Product findProduct(Long id) {
        return repository.findById(id).orElseThrow(ProductExceptionSupplier.productNotFound(id));
    }
}
