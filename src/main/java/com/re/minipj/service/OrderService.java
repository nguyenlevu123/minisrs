package com.re.minipj.service;

import com.re.minipj.dto.CartItem;
import com.re.minipj.dto.CheckoutForm;
import com.re.minipj.dto.ProductSalesDto;
import com.re.minipj.exception.InsufficientStockException;
import com.re.minipj.model.Order;
import com.re.minipj.model.OrderDetail;
import com.re.minipj.model.Product;
import com.re.minipj.repository.OrderDetailRepository;
import com.re.minipj.repository.OrderRepository;
import com.re.minipj.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderDetailRepository orderDetailRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository, OrderDetailRepository orderDetailRepository, ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.orderDetailRepository = orderDetailRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order checkout(CheckoutForm form, Map<Long, CartItem> cart) {
        if (cart.isEmpty()) {
            throw new IllegalArgumentException("Giỏ hàng đang trống");
        }

        Order order = new Order();
        order.setCustomerName(form.getCustomerName());
        order.setPhone(form.getPhone());
        order.setAddress(form.getAddress());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.values()) {
            Product product = productRepository.findById(item.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sản phẩm"));
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException("Sản phẩm " + product.getName() + " không đủ số lượng");
            }

            product.setStock(product.getStock() - item.getQuantity());
            OrderDetail detail = new OrderDetail();
            detail.setProduct(product);
            detail.setQuantity(item.getQuantity());
            detail.setUnitPrice(product.getPrice());
            detail.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            order.addDetail(detail);
            total = total.add(detail.getLineTotal());
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public BigDecimal getTotalRevenue() {
        return orderRepository.getTotalRevenue();
    }

    public List<ProductSalesDto> getTopSellingProducts() {
        return orderDetailRepository.findBestSellingProducts(PageRequest.of(0, 5));
    }
}
