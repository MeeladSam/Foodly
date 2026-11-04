package observer;

import domain.Order;
import domain.OrderStatus;

public interface OrderStatusObserver {

    void onStatusChanged(
        Order order,
        OrderStatus oldStatus,
        OrderStatus newStatus
    );
}