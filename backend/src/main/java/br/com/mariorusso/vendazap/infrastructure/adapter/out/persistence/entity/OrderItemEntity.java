package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    public UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    public OrderEntity order;

    @Column(name = "product_id")
    public UUID productId;

    @Column(name = "product_name", nullable = false, length = 120)
    public String productName;

    @Column(name = "unit_price_cents", nullable = false)
    public long unitPriceCents;

    @Column(name = "quantity", nullable = false)
    public int quantity;

    @Column(name = "notes", length = 200)
    public String notes;
}
