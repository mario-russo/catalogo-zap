package br.com.mariorusso.vendazap.domain.policy;

import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.model.OrderItem;
import br.com.mariorusso.vendazap.domain.model.Store;
import br.com.mariorusso.vendazap.domain.vo.DeliveryType;
import br.com.mariorusso.vendazap.domain.vo.PaymentMethod;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class WhatsAppMessageFormatter {

    private WhatsAppMessageFormatter() {
    }

    public static String formatMessage(Store store, Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("*Novo Pedido #").append(order.getCode()).append("*\n");
        sb.append("Loja: ").append(store.getName()).append("\n");
        sb.append("Cliente: ").append(order.getCustomerName()).append("\n\n");

        sb.append("*Itens:*\n");
        for (OrderItem item : order.getItems()) {
            sb.append("- ").append(item.quantity()).append("x ")
                    .append(item.productName()).append(" (")
                    .append(item.lineTotal().formatBrl()).append(")\n");
            if (item.notes() != null) {
                sb.append("  Obs: ").append(item.notes()).append("\n");
            }
        }

        sb.append("\nSubtotal: ").append(order.getSubtotal().formatBrl()).append("\n");
        if (order.getDeliveryType() == DeliveryType.DELIVERY) {
            sb.append("Taxa de entrega: ").append(order.getDeliveryFee().formatBrl()).append("\n");
            sb.append("Entrega: ").append(order.getAddress()).append("\n");
        } else {
            sb.append("Tipo: Retirada na loja\n");
        }

        sb.append("Pagamento: ").append(order.getPaymentMethod().label());
        if (order.getPaymentMethod() == PaymentMethod.CASH && order.getChangeFor() != null) {
            sb.append(" (Troco para ").append(order.getChangeFor().formatBrl()).append(")");
        }
        sb.append("\n");

        if (order.getNotes() != null) {
            sb.append("Observações: ").append(order.getNotes()).append("\n");
        }

        sb.append("\n*Total: ").append(order.getTotal().formatBrl()).append("*");
        return sb.toString();
    }

    public static String buildWhatsAppUrl(Store store, Order order) {
        String message = formatMessage(store, order);
        String encoded = URLEncoder.encode(message, StandardCharsets.UTF_8).replace("+", "%20");
        return "https://wa.me/" + store.getWhatsapp().digits() + "?text=" + encoded;
    }
}
