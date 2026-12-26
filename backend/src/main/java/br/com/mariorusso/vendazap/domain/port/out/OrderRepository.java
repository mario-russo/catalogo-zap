package br.com.mariorusso.vendazap.domain.port.out;

import br.com.mariorusso.vendazap.domain.model.DashboardMetrics;
import br.com.mariorusso.vendazap.domain.model.Order;
import br.com.mariorusso.vendazap.domain.pagination.PageQuery;
import br.com.mariorusso.vendazap.domain.pagination.PageResult;
import br.com.mariorusso.vendazap.domain.vo.OrderStatus;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    long nextOrderCodeForStore(UUID storeId);
    PageResult<Order> findPageByStore(UUID storeId, OrderStatus status, PageQuery pageQuery);
    DashboardMetrics getDashboardMetrics(UUID storeId, Instant todayStart, Instant monthStart);
}
