package com.cdac.helpdesk.repository;

import com.cdac.helpdesk.entity.Category;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CategoryRepository extends MongoRepository<Category, String> {
    List<Category> findByActiveTrue();
    Optional<Category> findByNameIgnoreCase(String name);
}
