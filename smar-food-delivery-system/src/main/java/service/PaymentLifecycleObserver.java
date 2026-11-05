package service;

import domain.Order;
import domain.OrderStatus;
import observer.OrderStatusObserver;

public class PaymentLifecycleObserver implements OrderStatusObserver {

    private final PaymentService paymentService;

    public PaymentLifecycleObserver(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Override
    public void onStatusChanged(Order order, OrderStatus oldStatus, OrderStatus newStatus) {
        if (newStatus == OrderStatus.DELIVERED) {
            paymentService.completePayment(order.getId());
        } else if (newStatus == OrderStatus.CANCELLED) {
            paymentService.cancelPayment(order.getId());
        }
    }
}
