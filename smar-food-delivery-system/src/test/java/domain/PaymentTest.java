package domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PaymentTest {

    @Test
    void newPaymentIsPending() {
        Payment payment = new Payment(1, PaymentMethod.CASH, 61.0, 100.0);

        assertEquals(PaymentStatus.PENDING, payment.getStatus());
        assertEquals(39.0, payment.getChange(), 0.001);
    }

    @Test
    void exactCashHasNoChange() {
        assertEquals(0.0, new Payment(1, PaymentMethod.CASH, 61.5, 61.5).getChange(), 0.001);
    }

    @Test
    void pendingPaymentCanBePaid() {
        Payment payment = new Payment(1, PaymentMethod.CASH, 61.0, 100.0);
        payment.markPaid();

        assertEquals(PaymentStatus.PAID, payment.getStatus());
    }

    @Test
    void paidPaymentCannotChange() {
        Payment payment = new Payment(1, PaymentMethod.CASH, 61.0, 100.0);
        payment.markPaid();

        assertThrows(IllegalStateException.class, payment::markPaid);
        assertThrows(IllegalStateException.class, payment::cancel);
        assertEquals(PaymentStatus.PAID, payment.getStatus());
    }

    @Test
    void cancelledPaymentCannotBePaid() {
        Payment payment = new Payment(1, PaymentMethod.CASH, 61.0, 100.0);
        payment.cancel();

        assertThrows(IllegalStateException.class, payment::markPaid);
        assertEquals(PaymentStatus.CANCELLED, payment.getStatus());
    }

    @Test
    void idCanBeSetOnce() {
        Payment payment = new Payment(1, PaymentMethod.CASH, 61.0, 100.0);
        payment.setId(3);

        assertThrows(IllegalStateException.class, () -> payment.setId(4));
        assertThrows(IllegalArgumentException.class,
                () -> new Payment(1, PaymentMethod.CASH, 1, 1).setId(0));
        assertEquals(3, payment.getId());
    }
}
