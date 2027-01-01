package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.exception.BusinessRuleException;
import br.com.mariorusso.vendazap.domain.exception.ForbiddenOperationException;
import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.IdempotencyKey;
import br.com.mariorusso.vendazap.domain.vo.Money;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;
import br.com.mariorusso.vendazap.domain.vo.PhoneNumber;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class Order {

    private final UUID id;
    private final UUID storeId;
    private final long code;
    private final IdempotencyKey idempotencyKey;
    private final String customerName;
    private final PhoneNumber customerPhone;
    private final DeliveryType deliveryType;
    private final String address;
    private final PaymentMethod paymentMethod;
    private final Money changeFor;
    private final String notes;
    private final List<OrderItem> items;
    private final Money subtotal;
    private final Money deliveryFee;
    private final Money total;
    private OrderStatus status;
    private final Instant createdAt;

    private Order(
            UUID id,
            UUID storeId,
            long code,
            IdempotencyKey idempotencyKey,
            String customerName,
            PhoneNumber customerPhone,
            DeliveryType deliveryType,
            String address,
            PaymentMethod paymentMethod,
            Money changeFor,
            String notes,
            List<OrderItem> items,
            Money subtotal,
            Money deliveryFee,
            Money total,
            OrderStatus status,
            Instant createdAt
    ) {
        this.id = id;
        this.storeId = storeId;
        this.code = code;
        this.idempotencyKey = idempotencyKey;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.deliveryType = deliveryType;
        this.address = address;
        this.paymentMethod = paymentMethod;
        this.changeFor = changeFor;
        this.notes = notes;
        this.items = List.copyOf(items);
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.total = total;
        this.status = status;
        this.createdAt = createdAt;
    }

    public static Order place(
            Store store,
            long code,
            String customerName,
            PhoneNumber customerPhone,
            DeliveryType deliveryType,
            String address,
            PaymentMethod paymentMethod,
            Money changeFor,
            String notes,
            List<OrderItem> items
    ) {
        return place(store, code, null, customerName, customerPhone, deliveryType, address, paymentMethod, changeFor, notes, items);
    }

    public static Order place(
            Store store,
            long code,
            IdempotencyKey idempotencyKey,
            String customerName,
            PhoneNumber customerPhone,
            DeliveryType deliveryType,
            String address,
            PaymentMethod paymentMethod,
            Money changeFor,
            String notes,
            List<OrderItem> items
    ) {
        if (store == null) {
            throw new InvalidDomainValueException("Loja é obrigatória.");
        }
        store.assertOpenForOrders();

        if (customerName == null || customerName.isBlank() || customerName.trim().length() > 120) {
            throw new InvalidDomainValueException("Nome do cliente é obrigatório (máx. 120 caracteres).");
        }
        if (deliveryType == null) {
            throw new InvalidDomainValueException("Tipo de entrega é obrigatório.");
        }
        String normalizedAddress = (address == null || address.isBlank()) ? null : address.trim();
        if (deliveryType == DeliveryType.DELIVERY && normalizedAddress == null) {
            throw new InvalidDomainValueException("Endereço é obrigatório para pedidos de entrega.");
        }
        if (normalizedAddress != null && normalizedAddress.length() > 300) {
            throw new InvalidDomainValueException("Endereço deve ter no máximo 300 caracteres.");
        }
        if (paymentMethod == null) {
            throw new InvalidDomainValueException("Forma de pagamento é obrigatória.");
        }
        if (items == null || items.isEmpty()) {
            throw new InvalidDomainValueException("O pedido deve conter ao menos um item.");
        }
        if (items.size() > 50) {
            throw new InvalidDomainValueException("O pedido pode conter no máximo 50 itens.");
        }
        String normalizedNotes = (notes == null || notes.isBlank()) ? null : notes.trim();
        if (normalizedNotes != null && normalizedNotes.length() > 400) {
            throw new InvalidDomainValueException("Observação do pedido deve ter no máximo 400 caracteres.");
        }

        Money subtotal = items.stream()
                .map(OrderItem::lineTotal)
                .reduce(Money.zero(), Money::add);

        Money deliveryFee = deliveryType == DeliveryType.DELIVERY ? store.getDeliveryFee() : Money.zero();
        Money total = subtotal.add(deliveryFee);

        Money effectiveChangeFor = paymentMethod == PaymentMethod.CASH ? changeFor : null;
        if (effectiveChangeFor != null && effectiveChangeFor.compareTo(total) < 0) {
            throw new InvalidDomainValueException("Valor para troco deve ser maior ou igual ao total do pedido.");
        }

        return new Order(
                UUID.randomUUID(),
                store.getId(),
                code,
                idempotencyKey,
                customerName.trim(),
                customerPhone,
                deliveryType,
                normalizedAddress,
                paymentMethod,
                effectiveChangeFor,
                normalizedNotes,
                items,
                subtotal,
                deliveryFee,
                total,
                OrderStatus.NEW,
                Instant.now()
        );
    }

    public static Order reconstitute(
            UUID id,
            UUID storeId,
            long code,
            IdempotencyKey idempotencyKey,
            String customerName,
            PhoneNumber customerPhone,
            DeliveryType deliveryType,
            String address,
            PaymentMethod paymentMethod,
            Money changeFor,
            String notes,
            List<OrderItem> items,
            Money subtotal,
            Money deliveryFee,
            Money total,
            OrderStatus status,
            Instant createdAt
    ) {
        return new Order(
                id, storeId, code, idempotencyKey, customerName, customerPhone, deliveryType, address,
                paymentMethod, changeFor, notes, items, subtotal, deliveryFee, total, status, createdAt
        );
    }

    public void transitionTo(OrderStatus targetStatus) {
        if (!status.canTransitionTo(targetStatus)) {
            throw new BusinessRuleException(
                    "INVALID_ORDER_TRANSITION",
                    "Não é possível alterar o status do pedido de " + status + " para " + targetStatus + "."
            );
        }
        this.status = targetStatus;
    }

    public void assertBelongsTo(UUID expectedStoreId) {
        if (!this.storeId.equals(expectedStoreId)) {
            throw new ForbiddenOperationException("Pedido não pertence à sua loja.");
        }
    }

    public UUID getId() { return id; }
    public UUID getStoreId() { return storeId; }
    public long getCode() { return code; }
    public IdempotencyKey getIdempotencyKey() { return idempotencyKey; }
    public String getCustomerName() { return customerName; }
    public PhoneNumber getCustomerPhone() { return customerPhone; }
    public DeliveryType getDeliveryType() { return deliveryType; }
    public String getAddress() { return address; }
    public PaymentMethod getPaymentMethod() { return paymentMethod; }
    public Money getChangeFor() { return changeFor; }
    public String getNotes() { return notes; }
    public List<OrderItem> getItems() { return items; }
    public Money getSubtotal() { return subtotal; }
    public Money getDeliveryFee() { return deliveryFee; }
    public Money getTotal() { return total; }
    public OrderStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
