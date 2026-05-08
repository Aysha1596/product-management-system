package com.aysha.product_service.Services;

import com.aysha.product_service.Dtos.ProductRequest;
import com.aysha.product_service.Dtos.ProductResponse;
import com.aysha.product_service.Entity.Category;
import com.aysha.product_service.Entity.Product;
import com.aysha.product_service.Entity.Tag;
import com.aysha.product_service.Exceptions.ProductNotFoundException;
import com.aysha.product_service.Repository.CategoryRepository;
import com.aysha.product_service.Repository.ProductRepository;
import com.aysha.product_service.Repository.TagRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private ProductProducer productProducer;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private ProductServiceImpl productService;

    // -------------------------------
    // TEST 1: getProductById SUCCESS
    // -------------------------------
    @Test
    void shouldReturnProductWhenIdExists() {

        Product product = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Dell Inspiron")
                .price(60000.0)
                .quantity(5)
                .build();

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(1L);

        assertEquals("Laptop", response.getName());
        assertEquals(60000.0, response.getPrice());
        assertEquals(5, response.getQuantity());
    }

    // -----------------------------------
    // TEST 2: getProductById EXCEPTION
    // -----------------------------------
    @Test
    void shouldThrowExceptionWhenProductNotFound() {

        when(productRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class,
                () -> productService.getProductById(1L));
    }

    // -----------------------------------
    // TEST 3: addProduct SUCCESS
    // -----------------------------------
    @Test
    void shouldCreateProductSuccessfully() {

        // ---------- Arrange ----------

        ProductRequest request = ProductRequest.builder()
                .name("Laptop")
                .description("Dell Inspiron")
                .price(60000.0)
                .quantity(5)
                .categoryId(1L)
                .tagIds(List.of(1L, 2L))
                .manufacturer("Dell")
                .warranty("2 Years")
                .color("Black")
                .weight(2.5)
                .build();

        Category category = Category.builder()
                .id(1L)
                .name("Electronics")
                .build();

        List<Tag> tags = List.of(
                Tag.builder().id(1L).name("Electronics").build(),
                Tag.builder().id(2L).name("Office").build()
        );

        Product savedProduct = Product.builder()
                .id(1L)
                .name("Laptop")
                .description("Dell Inspiron")
                .price(60000.0)
                .quantity(5)
                .category(category)
                .tags(tags)
                .build();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(tagRepository.findAllById(List.of(1L, 2L)))
                .thenReturn(tags);

        when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        when(restTemplate.postForObject(anyString(), any(), eq(String.class)))
                .thenReturn("success");

        // ---------- Act ----------

        ProductResponse response = productService.addProduct(request);

        // ---------- Assert ----------

        assertEquals("Laptop", response.getName());
        assertEquals("Electronics", response.getCategoryName());
        assertEquals(2, response.getTags().size());

        // ---------- Verify ----------

        verify(productRepository).save(any(Product.class));
        verify(productProducer).sendMessage(anyString());
        verify(restTemplate).postForObject(anyString(), any(), eq(String.class));
    }

    @Test
    void shouldThrowExceptionWhenCategoryNotFound() {

        ProductRequest request = ProductRequest.builder()
                .categoryId(1L)
                .build();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> productService.addProduct(request));
    }
}