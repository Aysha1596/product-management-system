package com.aysha.product_service.Repository;

import com.aysha.product_service.Entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}