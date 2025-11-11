package com.example.store.entity;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ProductAttributeId implements Serializable {
    private Long productId;
    private Long attributeId;

    // Обязательный конструктор по умолчанию
    public ProductAttributeId() {
    }

    // Дополнительный конструктор для удобства
    public ProductAttributeId(Long productId, Long attributeId) {
        this.productId = productId;
        this.attributeId = attributeId;
    }

    // Геттеры и сеттеры
    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getAttributeId() {
        return attributeId;
    }

    public void setAttributeId(Long attributeId) {
        this.attributeId = attributeId;
    }

    // Правильная реализация equals
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProductAttributeId that = (ProductAttributeId) o;
        return Objects.equals(productId, that.productId) &&
                Objects.equals(attributeId, that.attributeId);
    }

    // Правильная реализация hashCode
    @Override
    public int hashCode() {
        return Objects.hash(productId, attributeId);
    }
}