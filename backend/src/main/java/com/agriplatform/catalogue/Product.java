package com.agriplatform.catalogue;

import com.agriplatform.catalogue.api.Products;
import com.agriplatform.shared.BaseRecord;
import com.agriplatform.shared.CurrencyCode;
import com.agriplatform.shared.Unit;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "products")
class Product extends BaseRecord {

    @Column(name = "company_id", nullable = false)
    private UUID companyId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 200)
    private String category;

    @Column(nullable = false, length = 200)
    private String grade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Unit unit;

    @Column(name = "quantity_available", nullable = false, precision = 14, scale = 3)
    private BigDecimal quantityAvailable;

    @Column(name = "price_minor", nullable = false)
    private long priceMinor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Products.Status status;

    protected Product() {}

    Product(UUID id, UUID companyId, String name, String category, String grade, Unit unit,
            BigDecimal quantityAvailable, long priceMinor, CurrencyCode currency, Products.Status status) {
        super(id);
        this.companyId = companyId;
        this.name = name;
        this.category = category;
        this.grade = grade;
        this.unit = unit;
        this.quantityAvailable = quantityAvailable;
        this.priceMinor = priceMinor;
        this.currency = currency;
        this.status = status;
    }

    UUID getCompanyId() { return companyId; }
    String getName() { return name; }
    String getCategory() { return category; }
    String getGrade() { return grade; }
    Unit getUnit() { return unit; }
    BigDecimal getQuantityAvailable() { return quantityAvailable; }
    long getPriceMinor() { return priceMinor; }
    CurrencyCode getCurrency() { return currency; }
    Products.Status getStatus() { return status; }
}
