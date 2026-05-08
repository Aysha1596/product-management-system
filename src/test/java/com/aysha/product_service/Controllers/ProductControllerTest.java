package com.aysha.product_service.Controllers;

import com.aysha.product_service.Dtos.ProductRequest;
import com.aysha.product_service.Dtos.ProductResponse;
import com.aysha.product_service.Services.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ProductControllerTest {

    private MockMvc mockMvc;

    private ProductService productService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setup() {

        productService = Mockito.mock(ProductService.class);

        ProductController controller = new ProductController(productService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();

        objectMapper = new ObjectMapper();
    }

    @Test
    void shouldReturnProductById() throws Exception {

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Laptop")
                .price(60000.0)
                .quantity(5)
                .categoryName("Electronics")
                .build();

        when(productService.getProductById(1L)).thenReturn(response);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Laptop"));
    }
    @Test
    void shouldCreateProduct() throws Exception {

        ProductRequest request = ProductRequest.builder()
                .name("Laptop")
                .description("Dell Inspiron")
                .price(60000.0)
                .quantity(5)
                .categoryId(1L)
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Laptop")
                .price(60000.0)
                .quantity(5)
                .categoryName("Electronics")
                .build();

        when(productService.addProduct(Mockito.any(ProductRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/products")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Laptop"));
    }

    @Test
    void shouldUpdateProduct() throws Exception {

        ProductRequest request = ProductRequest.builder()
                .name("Updated Laptop")
                .description("Updated Dell")   // ✅ ADD THIS
                .price(65000.0)
                .quantity(10)
                .categoryId(1L)
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .name("Updated Laptop")
                .price(65000.0)
                .quantity(10)
                .categoryName("Electronics")
                .build();

        when(productService.updateProduct(Mockito.eq(1L), Mockito.any(ProductRequest.class)))
                .thenReturn(response);

        mockMvc.perform(put("/products/1")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())   // ✅ now will pass
                .andExpect(jsonPath("$.data.name").value("Updated Laptop"));
    }
    @Test
    void shouldDeleteProduct() throws Exception {

        when(productService.deleteProduct(1L))
                .thenReturn("Product deleted successfully");

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("Product deleted successfully"));
    }
}