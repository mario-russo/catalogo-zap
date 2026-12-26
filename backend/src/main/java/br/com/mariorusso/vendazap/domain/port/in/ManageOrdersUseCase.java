package br.com.mariorusso.vendazap.domain.port.in;

import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;

import java.util.UUID;

public interface ManageOrdersUseCase {

    PageResult<Order> listOrders(UUID storeId, OrderStatus status, PageQuery pageQuery);

    Order getOrder(UUID storeId, UUID orderId);

    Order updateOrderStatus(UUID storeId, UUID orderId, OrderStatus targetStatus);
}
