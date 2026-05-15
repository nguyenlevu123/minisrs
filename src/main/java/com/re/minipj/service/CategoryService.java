package com.re.minipj.service;

import com.re.minipj.model.Category;
import com.re.minipj.repository.CategoryRepository;
import com.re.minipj.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy danh mục"));
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    public boolean deleteIfEmpty(Long id) {
        if (productRepository.existsByCategoryId(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
