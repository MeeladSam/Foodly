package service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import domain.Order;
import domain.OrderStatus;
import domain.Payment;
import domain.PaymentMethod;
import domain.PaymentStatus;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;
import strategy.DistanceDeliveryFee;

class OrderPaymentTest {

    private static final int CUSTOMER = 1;
    private static final int BURGER_HOUSE = 1;
    private static final int BEEF_BURGER = 1;

    private PricingService morningPricing() {
        TimeService time = mock(TimeService.class);
        when(time.now()).thenReturn(LocalDateTime.of(2026, 1, 15, 10, 0));
        return new PricingService(new DistanceDeliveryFee(), time);
    }

    private OrderService service() {
        return new OrderService(new InMemoryDatabase(), morningPricing());
    }

    private Order pay(OrderService service, PaymentMethod method, double cash)
            throws InvalidOrderException {
        return service.placeOrder(CUSTOMER, BURGER_HOUSE, "Street 1, Tulkarm", 2.0, 34.0,
                Map.of(BEEF_BURGER, 2), false, null, method, cash);
    }

    private void deliver(Order order) {
        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);
    }

    @Test
    void validPaymentIsProcessedWithOrder() throws Exception {
        OrderService service = service();
        Order order = pay(service, PaymentMethod.CASH, 100.0);

        Payment payment = service.getPayment(order.getId());

        assertEquals(order.getTotal(), payment.getAmount(), 0.001);
        assertEquals(100.0 - order.getTotal(), payment.getChange(), 0.001);
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
    }

    @Test
    void invalidPaymentRejectsOrder() {
        OrderService service = service();

        assertThrows(InvalidPaymentException.class, () -> pay(service, PaymentMethod.CASH, 10.0));
        assertTrue(service.getOrdersForCustomer(CUSTOMER).isEmpty());
    }

    @Test
    void orderWithoutPaymentDetailsPaysExactAmount() throws Exception {
        OrderService service = service();
        Order order = service.placeOrder(CUSTOMER, BURGER_HOUSE, "Street 1, Tulkarm",
                2.0, 34.0, Map.of(BEEF_BURGER, 2));

        assertEquals(0.0, service.getPayment(order.getId()).getChange(), 0.001);
    }

    @Test
    void deliveryMarksPaymentPaid() throws Exception {
        OrderService service = service();
        Order order = pay(service, PaymentMethod.CASH, 100.0);

        deliver(order);

        assertEquals(PaymentStatus.PAID, service.getPayment(order.getId()).getStatus());
    }

    @Test
    void cancellingOrderCancelsPayment() throws Exception {
        OrderService service = service();
        Order order = pay(service, PaymentMethod.CASH, 100.0);

        service.cancelOrder(order.getId());

        assertEquals(PaymentStatus.CANCELLED, service.getPayment(order.getId()).getStatus());
    }

    @Test
    void orderServiceUsesPaymentService() throws Exception {
        PaymentService payments = mock(PaymentService.class);
        OrderService service = new OrderService(new InMemoryDatabase(), morningPricing(), payments);

        Order order = pay(service, PaymentMethod.CASH, 100.0);

        verify(payments).validate(order, PaymentMethod.CASH, 100.0);
        verify(payments).processPayment(order, PaymentMethod.CASH, 100.0);
    }

    @Test
    void rejectedPaymentStopsOrderBeforeSaving() throws Exception {
        PaymentService payments = mock(PaymentService.class);
        doThrow(new InvalidPaymentException("Card declined"))
                .when(payments).validate(any(), any(), anyDouble());
        OrderService service = new OrderService(new InMemoryDatabase(), morningPricing(), payments);

        assertThrows(InvalidPaymentException.class, () -> pay(service, PaymentMethod.CASH, 100.0));
        verify(payments, never()).processPayment(any(), any(), anyDouble());
        assertTrue(service.getOrdersForCustomer(CUSTOMER).isEmpty());
    }

    @Test
    void deliveryNotifiesPaymentService() throws Exception {
        PaymentService payments = mock(PaymentService.class);
        OrderService service = new OrderService(new InMemoryDatabase(), morningPricing(), payments);
        Order order = pay(service, PaymentMethod.CASH, 100.0);

        deliver(order);

        verify(payments).completePayment(order.getId());
        verify(payments, never()).cancelPayment(anyInt());
    }
}
