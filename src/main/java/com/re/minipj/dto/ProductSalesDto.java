package com.re.minipj.dto;

public class ProductSalesDto {
    private final Long productId;
    private final String productName;
    private final Long soldQuantity;

    public ProductSalesDto(Long productId, String productName, Long soldQuantity) {
        this.productId = productId;
        this.productName = productName;
        this.soldQuantity = soldQuantity;
    }

    public Long getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public Long getSoldQuantity() {
        return soldQuantity;
    }
}
