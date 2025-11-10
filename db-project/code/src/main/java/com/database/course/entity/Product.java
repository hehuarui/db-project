package com.database.course.entity;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * 商品实体类
 * Product Entity
 */
public class Product {
    private Long productId;
    private String name;
    private BigDecimal price;
    private Integer categoryId;
    private String description;
    private Timestamp createTime;

    public Product() {
    }

    public Product(String name, BigDecimal price, Integer categoryId, String description) {
        this.name = name;
        this.price = price;
        this.categoryId = categoryId;
        this.description = description;
    }

    // Getters and Setters
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Timestamp createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "Product{" +
                "productId=" + productId +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", categoryId=" + categoryId +
                ", description='" + description + '\'' +
                ", createTime=" + createTime +
                '}';
    }
}
