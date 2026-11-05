package service;

import domain.Order;
import domain.OrderStatus;
import domain.Payment;
import domain.PaymentMethod;
import domain.PaymentStatus;
import java.util.Locale;
import persistence.InMemoryDatabase;
import persistence.PaymentRepository;

public class CashPaymentService implements PaymentService {

    private final InMemoryDatabase database;
    private final PaymentRepository paymentRepository;

    public CashPaymentService(InMemoryDatabase database) {
        this.database = database;
        this.paymentRepository = new PaymentRepository(database);
    }

    @Override
    public void validate(Order order, PaymentMethod method, double cashGiven)
            throws InvalidPaymentException {

        if (method != PaymentMethod.CASH) {
            throw new InvalidPaymentException("Only cash payment is supported.");
        }

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new InvalidPaymentException("Cannot pay for a cancelled order.");
        }

        if (!Double.isFinite(cashGiven) || cashGiven <= 0) {
            throw new InvalidPaymentException("Cash amount must be a positive number.");
        }

        if (cashGiven + 0.005 < order.getTotal()) {
            throw new InvalidPaymentException(String.format(Locale.US,
                    "Cash amount %.2f NIS is less than the total %.2f NIS.",
                    cashGiven, order.getTotal()));
        }
    }

    @Override
    public Payment processPayment(Order order, PaymentMethod method, double cashGiven)
            throws InvalidPaymentException {

        synchronized (database) {
            validate(order, method, cashGiven);

            if (paymentRepository.findByOrderId(order.getId()) != null) {
                throw new InvalidPaymentException(
                        "Order #" + order.getId() + " already has a payment.");
            }

            return paymentRepository.save(
                    new Payment(order.getId(), method, order.getTotal(), cashGiven));
        }
    }

    @Override
    public Payment findPayment(int orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    @Override
    public void completePayment(int orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId);

        if (payment != null && payment.getStatus() == PaymentStatus.PENDING) {
            payment.markPaid();
        }
    }

    @Override
    public void cancelPayment(int orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId);

        if (payment != null && payment.getStatus() == PaymentStatus.PENDING) {
            payment.cancel();
        }
    }
}
