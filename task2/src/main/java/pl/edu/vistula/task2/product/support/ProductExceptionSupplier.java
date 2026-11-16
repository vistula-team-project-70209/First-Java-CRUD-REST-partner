package pl.edu.vistula.task2.product.support;

import java.util.function.Supplier;
import pl.edu.vistula.task2.product.support.exception.ProductNotFoundException;

public final class ProductExceptionSupplier {
    private ProductExceptionSupplier() { }

    public static Supplier<ProductNotFoundException> productNotFound(Long id) {
        return () -> new ProductNotFoundException(id);
    }
}
