package br.com.mariorusso.vendazap.infrastructure.adapter.out.persistence.entity;

import br.com.mariorusso.vendazap.domain.vo.Plan;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stores")
public class StoreEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    public UUID id;

    @Column(name = "owner_id", nullable = false, unique = true, updatable = false)
    public UUID ownerId;

    @Column(name = "name", nullable = false, length = 100)
    public String name;

    @Column(name = "slug", nullable = false, unique = true, length = 60)
    public String slug;

    @Column(name = "whatsapp", nullable = false, length = 20)
    public String whatsapp;

    @Column(name = "description", length = 400)
    public String description;

    @Column(name = "logo_url", length = 500)
    public String logoUrl;

    @Column(name = "primary_color", nullable = false, length = 7)
    public String primaryColor;

    @Column(name = "delivery_fee_cents", nullable = false)
    public long deliveryFeeCents;

    @Column(name = "pix_key", length = 140)
    public String pixKey;

    @Column(name = "is_open", nullable = false)
    public boolean isOpen;

    @Enumerated(EnumType.STRING)
    @Column(name = "plan", nullable = false, length = 20)
    public Plan plan;

    @Column(name = "plan_expires_at")
    public Instant planExpiresAt;

    @Column(name = "order_seq", nullable = false)
    public long orderSeq = 1000L;

    @Column(name = "created_at", nullable = false, updatable = false)
    public Instant createdAt;
}
