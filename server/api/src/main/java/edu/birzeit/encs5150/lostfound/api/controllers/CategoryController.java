package edu.birzeit.encs5150.lostfound.api.controllers;

import edu.birzeit.encs5150.lostfound.api.models.Category;
import edu.birzeit.encs5150.lostfound.api.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    CategoryService service;

    // GET /api/categories
    @GetMapping
    public List<Category> getAllCategories() {
        return service.getAll();
    }

    // POST /api/categories   body: {"name":"Keys","active":true}
    @PostMapping
    public Category addCategory(@RequestBody Category category) {
        return service.addCategory(category);
    }

    // PUT /api/categories/{id}   body: {"name":"Keys","active":false}
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Optional<Category> updated = service.updateCategory(id, category);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated.get());
    }
}
