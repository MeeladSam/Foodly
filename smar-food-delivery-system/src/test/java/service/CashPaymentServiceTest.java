package service;

import static org.junit.jupiter.api.Assertions.*;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Payment;
import domain.PaymentMethod;
import domain.PaymentStatus;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;
import persistence.OrderRepository;

class CashPaymentServiceTest {

    private CashPaymentService payments;
    private Order order;

    @BeforeEach
    void setUp() {
        InMemoryDatabase database = new InMemoryDatabase();
        payments = new CashPaymentService(database);

        order = new Order(1, 1, "Street 1, Tulkarm", 2.0, 30.0,
                List.of(new OrderItem(1, "Beef Burger", 2, 25.0)));
        order.setDeliveryFee(11.0);
        new OrderRepository(database).save(order);
    }

    @Test
    void validCashPaymentIsRecorded() throws Exception {
        Payment payment = payments.processPayment(order, PaymentMethod.CASH, 100.0);

        assertTrue(payment.getId() > 0);
        assertEquals(order.getId(), payment.getOrderId());
        assertEquals(61.0, payment.getAmount(), 0.001);
        assertEquals(39.0, payment.getChange(), 0.001);
        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertSame(payment, payments.findPayment(order.getId()));
    }

    @Test
    void exactCashIsAccepted() throws Exception {
        Payment payment = payments.processPayment(order, PaymentMethod.CASH, 61.0);

        assertEquals(0.0, payment.getChange(), 0.001);
    }

    @Test
    void notEnoughCashIsRejected() {
        InvalidPaymentException ex = assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, PaymentMethod.CASH, 50.0));

        assertEquals("Cash amount 50.00 NIS is less than the total 61.00 NIS.", ex.getMessage());
        assertNull(payments.findPayment(order.getId()));
    }

    @Test
    void invalidAmountsAreRejected() {
        assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, PaymentMethod.CASH, 0));
        assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, PaymentMethod.CASH, -20));
        assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, PaymentMethod.CASH, Double.NaN));
        assertNull(payments.findPayment(order.getId()));
    }

    @Test
    void missingMethodIsRejected() {
        assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, null, 100.0));
    }

    @Test
    void cancelledOrderCannotBePaid() {
        order.setStatus(OrderStatus.CANCELLED);

        assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, PaymentMethod.CASH, 100.0));
    }

    @Test
    void orderCannotBePaidTwice() throws Exception {
        payments.processPayment(order, PaymentMethod.CASH, 100.0);

        assertThrows(InvalidPaymentException.class,
                () -> payments.processPayment(order, PaymentMethod.CASH, 100.0));
    }

    @Test
    void completedPaymentIsMarkedPaid() throws Exception {
        payments.processPayment(order, PaymentMethod.CASH, 100.0);
        payments.completePayment(order.getId());

        assertEquals(PaymentStatus.PAID, payments.findPayment(order.getId()).getStatus());
    }

    @Test
    void cancelledPaymentIsMarkedCancelled() throws Exception {
        payments.processPayment(order, PaymentMethod.CASH, 100.0);
        payments.cancelPayment(order.getId());

        assertEquals(PaymentStatus.CANCELLED, payments.findPayment(order.getId()).getStatus());
    }
}
