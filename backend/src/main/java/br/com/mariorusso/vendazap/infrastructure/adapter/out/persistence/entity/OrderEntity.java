package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity;

import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
public class OrderEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    public UUID id;

    @Column(name = "store_id", nullable = false, updatable = false)
    public UUID storeId;

    @Column(name = "code", nullable = false, updatable = false)
    public long code;

    @Column(name = "idempotency_key", length = 64, updatable = false)
    public String idempotencyKey;

    @Column(name = "customer_name", nullable = false, length = 120)
    public String customerName;

    @Column(name = "customer_phone", length = 20)
    public String customerPhone;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_type", nullable = false, length = 20)
    public DeliveryType deliveryType;

    @Column(name = "address", length = 300)
    public String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 20)
    public PaymentMethod paymentMethod;

    @Column(name = "change_for_cents")
    public Long changeForCents;

    @Column(name = "notes", length = 400)
    public String notes;

    @Column(name = "subtotal_cents", nullable = false)
    public long subtotalCents;

    @Column(name = "delivery_fee_cents", nullable = false)
    public long deliveryFeeCents;

    @Column(name = "total_cents", nullable = false)
    public long totalCents;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    public OrderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    public Instant createdAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("productName ASC")
    public List<OrderItemEntity> items = new ArrayList<>();
}
