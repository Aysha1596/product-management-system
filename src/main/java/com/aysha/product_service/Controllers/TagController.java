package com.aysha.product_service.Controllers;

import com.aysha.product_service.Dtos.*;
import com.aysha.product_service.Services.TagService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
public class TagController {

    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    // ✅ ADD TAG

    @PostMapping
    public ResponseEntity<ApiResponse<TagResponse>> addTag(
            @Valid @RequestBody TagRequest request) {

        TagResponse response =
                tagService.addTag(request);

        return ResponseEntity.ok(
                ApiResponse.<TagResponse>builder()
                        .success(true)
                        .message("Tag created successfully")
                        .data(response)
                        .build()
        );
    }

    // ✅ GET ALL TAGS

    @GetMapping
    public ResponseEntity<ApiResponse<List<TagResponse>>> getAllTags() {

        List<TagResponse> response =
                tagService.getAllTags();

        return ResponseEntity.ok(
                ApiResponse.<List<TagResponse>>builder()
                        .success(true)
                        .message("Tags fetched successfully")
                        .data(response)
                        .build()
        );
    }
}
