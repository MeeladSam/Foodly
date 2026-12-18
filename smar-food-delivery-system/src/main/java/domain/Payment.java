package domain;

import java.util.Objects;

public class Payment {

    private int id;
    private final int orderId;
    private final PaymentMethod method;
    private final double amount;
    private final double cashGiven;
    private volatile PaymentStatus status;

    public Payment(int orderId, PaymentMethod method, double amount, double cashGiven) {
        this.orderId = orderId;
        this.method = Objects.requireNonNull(method);
        this.amount = amount;
        this.cashGiven = cashGiven;
        this.status = PaymentStatus.PENDING;
    }

    public synchronized int getId() {
        return id;
    }

    public synchronized void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Payment id must be positive.");
        }

        if (this.id != 0) {
            throw new IllegalStateException("Payment #" + this.id + " already has an id.");
        }

        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public double getAmount() {
        return amount;
    }

    public double getCashGiven() {
        return cashGiven;
    }

    public double getChange() {
        return Math.round((cashGiven - amount) * 100) / 100.0;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public synchronized void markPaid() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment is already " + status + ".");
        }

        status = PaymentStatus.PAID;
    }

    public synchronized void cancel() {
        if (status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Payment is already " + status + ".");
        }

        status = PaymentStatus.CANCELLED;
    }
}
