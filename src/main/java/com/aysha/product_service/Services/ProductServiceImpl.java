package com.aysha.product_service.Services;

import com.aysha.product_service.Dtos.ProductRequest;
import com.aysha.product_service.Dtos.ProductResponse;
import com.aysha.product_service.Entity.Product;
import com.aysha.product_service.Entity.ProductDetails;
import com.aysha.product_service.Entity.Tag;
import com.aysha.product_service.Entity.Category;
import com.aysha.product_service.Exceptions.ProductNotFoundException;
import com.aysha.product_service.Repository.CategoryRepository;
import com.aysha.product_service.Repository.ProductRepository;
import com.aysha.product_service.Repository.TagRepository;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ProductProducer productProducer;
    private final RestTemplate restTemplate;

    @Value("${notification.service.url}")
    private String notificationServiceUrl;

    public ProductServiceImpl(ProductRepository productRepository,
                              CategoryRepository categoryRepository,
                              TagRepository tagRepository,
                              ProductProducer productProducer,
                              RestTemplate restTemplate) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.productProducer = productProducer;
        this.restTemplate = restTemplate;
    }

    // ================= ADD PRODUCT =================
    @Transactional
    @Override
    public ProductResponse addProduct(ProductRequest request) {

        log.info("Creating product with name: {}", request.getName());

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() ->
                        new RuntimeException("Category not found with id: " + request.getCategoryId()));

        List<Tag> tags = tagRepository.findAllById(request.getTagIds());

        if (tags.size() != request.getTagIds().size()) {
            throw new RuntimeException("Some tags not found");
        }

        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .category(category)
                .tags(tags)
                .build();

        ProductDetails details = ProductDetails.builder()
                .manufacturer(request.getManufacturer())
                .warranty(request.getWarranty())
                .color(request.getColor())
                .weight(request.getWeight())
                .product(product)
                .build();

        product.setProductDetails(details);

        Product savedProduct = productRepository.save(product);

        log.info("Product saved successfully with id: {}", savedProduct.getId());

        // 🔥 External calls OUTSIDE transaction
        sendNotification(savedProduct);

        return mapToResponse(savedProduct);
    }

    // ================= GET ALL =================
    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= GET BY ID =================
    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductResponse getProductById(Long id) {
        log.info("Fetching product from DB for id: {}", id);

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + id));

        return mapToResponse(product);
    }

    // ================= UPDATE =================
    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found with id: " + id));

        existingProduct.setName(request.getName());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setQuantity(request.getQuantity());

        Product updatedProduct = productRepository.save(existingProduct);

        log.info("Product updated successfully with id: {}", id);

        return mapToResponse(updatedProduct);
    }

    // ================= DELETE =================
    @Override
    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    public String deleteProduct(Long id) {

        log.info("Deleting product with id: {}", id);

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found with id: " + id));

        productRepository.delete(existingProduct);

        log.info("Product deleted successfully with id: {}", id);

        return "Product deleted successfully";
    }

    // ================= PAGINATION =================
    @Override
    public Page<ProductResponse> getProductsWithPagination(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return productRepository.findAll(pageable)
                .map(this::mapToResponse);
    }

    // ================= SEARCH =================
    @Override
    public List<ProductResponse> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= FILTER =================
    @Override
    public List<ProductResponse> filterProducts(Double minPrice, Double maxPrice) {
        return productRepository.findByPriceBetween(minPrice, maxPrice)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // ================= CATEGORY =================
    @Override
    public List<ProductResponse> getProductsByCategory(Long categoryId) {

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new RuntimeException("Category not found with id: " + categoryId));

        return productRepository.findByCategoryId(category.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void sendNotification(Product product) {
        try {
            String message = "Product created: " + product.getName();

            productProducer.sendMessage(message);

            // 🔴 comment this for now
            // restTemplate.postForObject(notificationServiceUrl, message, String.class);

        } catch (Exception e) {
            log.error("Notification failed: {}", e.getMessage());
        }
    }

    private ProductResponse mapToResponse(Product product) {

        ProductDetails details = product.getProductDetails();

        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .categoryName(
                        product.getCategory() != null
                                ? product.getCategory().getName()
                                : null
                )
                .tags(
                        product.getTags() != null
                                ? product.getTags().stream().map(Tag::getName).toList()
                                : List.of()
                )
                .manufacturer(details != null ? details.getManufacturer() : null)
                .warranty(details != null ? details.getWarranty() : null)
                .color(details != null ? details.getColor() : null)
                .weight(details != null ? details.getWeight() : null)
                .build();
    }
}