package com.re.minipj.service;

import com.re.minipj.model.Product;
import com.re.minipj.repository.ProductRepository;
import com.re.minipj.specification.ProductSpecifications;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Page<Product> search(String keyword, BigDecimal minPrice, BigDecimal maxPrice, Long categoryId, Pageable pageable) {
        return productRepository.findAll(ProductSpecifications.matches(keyword, minPrice, maxPrice, categoryId), pageable);
    }

    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
