package com.aysha.product_service.Services;

import com.aysha.product_service.Dtos.ProductRequest;
import com.aysha.product_service.Dtos.ProductResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    ProductResponse addProduct(ProductRequest request);

    List<ProductResponse> getAllProducts();

    ProductResponse getProductById(Long id);

    ProductResponse updateProduct(Long id, ProductRequest request);

    String deleteProduct(Long id);

    Page<ProductResponse> getProductsWithPagination(
            int page,
            int size,
            String sortBy,
            String direction
    );

    List<ProductResponse> searchProducts(String name);

    List<ProductResponse> filterProducts(Double minPrice, Double maxPrice);

    List<ProductResponse> getProductsByCategory(Long categoryId);
}
