package com.aysha.product_service.Services;

import com.aysha.product_service.Dtos.TagRequest;
import com.aysha.product_service.Dtos.TagResponse;

import java.util.List;

public interface TagService {

    TagResponse addTag(TagRequest request);

    List<TagResponse> getAllTags();
}
