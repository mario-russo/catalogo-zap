package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
public class ProductEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    public UUID id;

    @Column(name = "store_id", nullable = false, updatable = false)
    public UUID storeId;

    @Column(name = "category_id")
    public UUID categoryId;

    @Column(name = "name", nullable = false, length = 120)
    public String name;

    @Column(name = "description", length = 600)
    public String description;

    @Column(name = "price_cents", nullable = false)
    public long priceCents;

    @Column(name = "image_url", length = 500)
    public String imageUrl;

    @Column(name = "is_available", nullable = false)
    public boolean isAvailable;

    @Column(name = "sort_order", nullable = false)
    public int sortOrder;

    @Column(name = "created_at", nullable = false, updatable = false)
    public Instant createdAt;
}
