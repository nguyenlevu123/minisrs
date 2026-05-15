package com.re.minipj.repository;

import com.re.minipj.dto.ProductSalesDto;
import com.re.minipj.model.OrderDetail;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderDetailRepository extends JpaRepository<OrderDetail, Long> {
    @Query("""
            select new com.re.minipj.dto.ProductSalesDto(p.id, p.name, sum(od.quantity))
            from OrderDetail od
            join od.product p
            group by p.id, p.name
            order by sum(od.quantity) desc
            """)
    List<ProductSalesDto> findBestSellingProducts(Pageable pageable);
}
