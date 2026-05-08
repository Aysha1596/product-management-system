package com.aysha.product_service.Services;

import com.aysha.product_service.Dtos.TagRequest;
import com.aysha.product_service.Dtos.TagResponse;
import com.aysha.product_service.Entity.Tag;
import com.aysha.product_service.Repository.TagRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagServiceImpl implements TagService {

    private final TagRepository tagRepository;

    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    public TagResponse addTag(TagRequest request) {

        Tag tag = Tag.builder()
                .name(request.getName())
                .build();

        Tag savedTag = tagRepository.save(tag);

        return TagResponse.builder()
                .id(savedTag.getId())
                .name(savedTag.getName())
                .build();
    }

    @Override
    public List<TagResponse> getAllTags() {

        return tagRepository.findAll()
                .stream()
                .map(tag -> TagResponse.builder()
                        .id(tag.getId())
                        .name(tag.getName())
                        .build())
                .toList();
    }
}
