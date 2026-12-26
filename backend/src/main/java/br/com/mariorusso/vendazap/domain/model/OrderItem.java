package br.com.mariorusso.vendazap.domain.model;

import br.com.mariorusso.vendazap.domain.exception.InvalidDomainValueException;
import br.com.mariorusso.vendazap.domain.vo.Money;

import java.util.UUID;

public record OrderItem(
        UUID id,
        UUID productId,
        String productName,
        Money unitPrice,
        int quantity,
        String notes
) {
    public OrderItem {
        if (id == null) {
            throw new InvalidDomainValueException("ID do item do pedido é obrigatório.");
        }
        if (productName == null || productName.isBlank()) {
            throw new InvalidDomainValueException("Nome do produto no item é obrigatório.");
        }
        if (unitPrice == null) {
            throw new InvalidDomainValueException("Preço unitário do item é obrigatório.");
        }
        if (quantity < 1 || quantity > 99) {
            throw new InvalidDomainValueException("Quantidade do item deve estar entre 1 e 99.");
        }
        productName = productName.trim();
        notes = (notes == null || notes.isBlank()) ? null : notes.trim();
        if (notes != null && notes.length() > 200) {
            throw new InvalidDomainValueException("Observação do item deve ter no máximo 200 caracteres.");
        }
    }

    public static OrderItem fromProduct(Product product, int quantity, String notes) {
        product.assertAvailable();
        return new OrderItem(
                UUID.randomUUID(),
                product.getId(),
                product.getName(),
                product.getPrice(),
                quantity,
                notes
        );
    }

    public Money lineTotal() {
        return unitPrice.multiply(quantity);
    }
}
