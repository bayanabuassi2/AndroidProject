package edu.birzeit.encs5150.lostfound.api.repositories;

import edu.birzeit.encs5150.lostfound.api.models.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // Spring Data builds the SQL from the method name:
    // SELECT * FROM categories WHERE LOWER(name) = LOWER(?)
    Optional<Category> findByNameIgnoreCase(String name);
}
