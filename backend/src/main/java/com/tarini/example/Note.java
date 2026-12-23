package com.tarini.example;

import com.tarini.shared.BaseRecord;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "example_notes")
class Note extends BaseRecord {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "price_minor", nullable = false)
    private long priceMinor;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    protected Note() {}

    Note(String title, long priceMinor) {
        this.title = title;
        this.priceMinor = priceMinor;
    }

    String getTitle() { return title; }
    long getPriceMinor() { return priceMinor; }
    String getCurrency() { return currency; }
}
