package persistence;

import domain.Payment;

public class PaymentRepository {

    private final InMemoryDatabase database;

    public PaymentRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public Payment save(Payment payment) {
        payment.setId(database.nextPaymentId());
        database.getPayments().add(payment);
        return payment;
    }

    public Payment findByOrderId(int orderId) {
        for (Payment payment : database.getPayments()) {
            if (payment.getOrderId() == orderId) {
                return payment;
            }
        }

        return null;
    }
}
