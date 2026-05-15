package com.re.minipj;

import com.re.minipj.model.Category;
import com.re.minipj.model.Product;
import com.re.minipj.repository.CategoryRepository;
import com.re.minipj.repository.ProductRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public DataInitializer(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        Category laptop = new Category();
        laptop.setName("Laptop");
        laptop.setDescription("Máy tính xách tay");
        categoryRepository.save(laptop);

        Category phone = new Category();
        phone.setName("Điện thoại");
        phone.setDescription("Thiết bị di động");
        categoryRepository.save(phone);

        createProduct("Laptop Văn phòng", "Cấu hình phù hợp học tập và làm việc", new BigDecimal("15000000"), 12, laptop);
        createProduct("Laptop Gaming", "Hiệu năng cao cho đồ họa và game", new BigDecimal("28000000"), 7, laptop);
        createProduct("Điện thoại Phổ thông", "Pin tốt, giá dễ tiếp cận", new BigDecimal("3500000"), 25, phone);
        createProduct("Điện thoại Cao cấp", "Camera tốt, màn hình đẹp", new BigDecimal("21000000"), 9, phone);
    }

    private void createProduct(String name, String description, BigDecimal price, int stock, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setStock(stock);
        product.setCategory(category);
        productRepository.save(product);
    }
}
