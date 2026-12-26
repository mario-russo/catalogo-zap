package br.com.mariorusso.vendazap.application.service;

import br.com.mariorusso.vendazap.domain.exception.ResourceNotFoundException;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.port.in.ManageOrdersUseCase;
import br.com.mariorusso.vendazap.domain.port.out.OrderRepository;
import br.com.mariorusso.vendazap.domain.port.out.TransactionPort;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;

import java.util.UUID;

public final class ManageOrdersApplicationService implements ManageOrdersUseCase {

    private final OrderRepository orderRepository;
    private final TransactionPort transactionPort;

    public ManageOrdersApplicationService(OrderRepository orderRepository, TransactionPort transactionPort) {
        this.orderRepository = orderRepository;
        this.transactionPort = transactionPort;
    }

    @Override
    public PageResult<Order> listOrders(UUID storeId, OrderStatus status, PageQuery pageQuery) {
        return orderRepository.findPageByStore(storeId, status, pageQuery);
    }

    @Override
    public Order getOrder(UUID storeId, UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido não encontrado."));
        order.assertBelongsTo(storeId);
        return order;
    }

    @Override
    public Order updateOrderStatus(UUID storeId, UUID orderId, OrderStatus targetStatus) {
        return transactionPort.runInTransaction(() -> {
            Order order = getOrder(storeId, orderId);
            order.transitionTo(targetStatus);
            return orderRepository.save(order);
        });
    }
}
