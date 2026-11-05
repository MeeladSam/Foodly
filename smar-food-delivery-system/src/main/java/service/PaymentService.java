package service;

import domain.Order;
import domain.Payment;
import domain.PaymentMethod;

public interface PaymentService {

    void validate(Order order, PaymentMethod method, double cashGiven)
            throws InvalidPaymentException;

    Payment processPayment(Order order, PaymentMethod method, double cashGiven)
            throws InvalidPaymentException;

    Payment findPayment(int orderId);

    void completePayment(int orderId);

    void cancelPayment(int orderId);
}
