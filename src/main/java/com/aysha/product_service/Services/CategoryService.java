package com.aysha.product_service.Services;

import com.aysha.product_service.Dtos.CategoryRequest;
import com.aysha.product_service.Dtos.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse addCategory(CategoryRequest request);

    List<CategoryResponse> getAllCategories();
}