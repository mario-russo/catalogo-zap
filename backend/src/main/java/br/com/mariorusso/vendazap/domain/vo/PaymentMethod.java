package br.com.mariorusso.vendazap.domain.vo;

public enum PaymentMethod {
    PIX("Pix"),
    CARD("Cartão na entrega"),
    CASH("Dinheiro");

    private final String label;

    PaymentMethod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
