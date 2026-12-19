package edu.birzeit.encs5150.lostfound.api.services;

import edu.birzeit.encs5150.lostfound.api.models.Category;
import edu.birzeit.encs5150.lostfound.api.repositories.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryService {

    @Autowired
    CategoryRepository categoryRepository;

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    /** Adds a category. If the name already exists, the existing one is returned (no duplicates). */
    public Category addCategory(Category category) {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
        String name = category.getName().trim();
        Optional<Category> existing = categoryRepository.findByNameIgnoreCase(name);
        if (existing.isPresent()) {
            return existing.get();
        }
        category.setId(null);
        category.setName(name);
        if (category.getActive() == null) {
            category.setActive(true);
        }
        return categoryRepository.save(category);
    }

    public Optional<Category> updateCategory(Long id, Category changes) {
        Optional<Category> found = categoryRepository.findById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        Category category = found.get();
        if (changes.getName() != null && !changes.getName().trim().isEmpty()) {
            Optional<Category> sameName = categoryRepository.findByNameIgnoreCase(changes.getName().trim());
            if (sameName.isPresent() && !sameName.get().getId().equals(id)) {
                throw new IllegalStateException("Another category already has this name");
            }
            category.setName(changes.getName().trim());
        }
        if (changes.getActive() != null) {
            category.setActive(changes.getActive());
        }
        return Optional.of(categoryRepository.save(category));
    }
}
