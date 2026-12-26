package br.com.mariorusso.vendazap.domain.vo;

public enum DeliveryType {
    DELIVERY("Entrega"),
    PICKUP("Retirada na loja");

    private final String label;

    DeliveryType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
