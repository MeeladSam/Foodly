package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import observer.OrderStatusObserver;
import observer.DriverAssignmentObserver;

public class Order {

    private volatile int id;
    private final int customerId;
    private final int restaurantId;
    private final String deliveryAddress;
    private final double deliveryX;
    private final double deliveryY;
    private final List<OrderItem> items;
    private final List<DriverAssignmentObserver> driverObservers = new ArrayList<>();
    private OrderProcessingMode processingMode = OrderProcessingMode.UNDECIDED;
    private long lastStatusChangeTime = System.nanoTime();
    private volatile OrderStatus status;
    private volatile Integer assignedDriverId;
    private volatile double deliveryFee;
    private volatile double discount;
    private volatile boolean express;

    private final List<OrderStatusObserver> observers =
            new ArrayList<>();

    public Order(int customerId, int restaurantId,
                 String deliveryAddress,
                 double deliveryX, double deliveryY,
                 List<OrderItem> items) {

        this.customerId = customerId;
        this.restaurantId = restaurantId;
        this.deliveryAddress = deliveryAddress;
        this.deliveryX = deliveryX;
        this.deliveryY = deliveryY;
        this.items = List.copyOf(items);
        this.status = OrderStatus.PENDING;
        this.assignedDriverId = null;
    }

    public synchronized int getId() {
        return id;
    }

    public synchronized void setId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Order id must be positive.");
        }

        if (this.id != 0) {
            throw new IllegalStateException("Order #" + this.id + " already has an id.");
        }

        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public int getRestaurantId() {
        return restaurantId;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public double getDeliveryX() {
        return deliveryX;
    }

    public double getDeliveryY() {
        return deliveryY;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public synchronized OrderStatus getStatus() {
        return status;
    }

    public synchronized void setStatus(OrderStatus newStatus) {
        Objects.requireNonNull(newStatus, "Order status cannot be null");

        if (this.status == newStatus) {
            return;
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Order #" + id + " is " + status + " and cannot be modified.");
        }

        if (!isValidTransition(this.status, newStatus)) {
            throw new IllegalStateException(
                    "Invalid order status transition: "
                    + this.status + " -> " + newStatus);
        }

        OrderStatus oldStatus = this.status;
        this.status = newStatus;
        this.lastStatusChangeTime = System.nanoTime();

        for (OrderStatusObserver observer : List.copyOf(observers)) {
            observer.onStatusChanged(this, oldStatus, newStatus);
        }
    }

    public boolean isFinished() {
        return status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED;
    }

    private boolean isValidTransition(OrderStatus current, OrderStatus next) {
        switch (current) {
            case PENDING:
                return next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
            case CONFIRMED:
                return next == OrderStatus.PREPARING;
            case PREPARING:
                return next == OrderStatus.READY;
            case READY:
                return next == OrderStatus.OUT_FOR_DELIVERY;
            case OUT_FOR_DELIVERY:
                return next == OrderStatus.DELIVERED;
            default:
                return false;
        }
    }

    public synchronized Integer getAssignedDriverId() {
        return assignedDriverId;
    }

    public synchronized void setAssignedDriverId(Integer assignedDriverId) {
        if (Objects.equals(this.assignedDriverId, assignedDriverId)) {
            return;
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Order #" + id + " is " + status + " and cannot be modified.");
        }

        this.assignedDriverId = assignedDriverId;

        if (assignedDriverId != null) {
            for (DriverAssignmentObserver observer : List.copyOf(driverObservers)) {
                observer.onDriverAssigned(this, assignedDriverId);
            }
        }
    }


    public void addStatusObserver(OrderStatusObserver observer) {
        observers.add(Objects.requireNonNull(observer));
    }

    public void removeStatusObserver(OrderStatusObserver observer) {
        observers.remove(observer);
    }

    public int getItemCount() {
        int count = 0;

        for (OrderItem item : items) {
            count += item.getQuantity();
        }

        return count;
    }

    public double getSubtotal() {
        double subtotal = 0;

        for (OrderItem item : items) {
            subtotal += item.getLineTotal();
        }

        return subtotal;
    }

    public synchronized double getDeliveryFee() {
        return deliveryFee;
    }

    public synchronized void setDeliveryFee(double deliveryFee) {
        if (!Double.isFinite(deliveryFee) || deliveryFee < 0) {
            throw new IllegalArgumentException("Delivery fee cannot be negative.");
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Order #" + id + " is " + status + " and cannot be modified.");
        }

        this.deliveryFee = deliveryFee;
    }

    public synchronized double getDiscount() {
        return discount;
    }

    public synchronized void setDiscount(double discount) {
        if (!Double.isFinite(discount) || discount < 0 || discount > getSubtotal()) {
            throw new IllegalArgumentException("Discount must be between 0 and the subtotal.");
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Order #" + id + " is " + status + " and cannot be modified.");
        }

        this.discount = discount;
    }

    public boolean isExpress() {
        return express;
    }

    public synchronized void applyPricing(PriceQuote quote) {
        setDeliveryFee(quote.getDeliveryFee());
        setDiscount(quote.getDiscount());
        this.express = quote.isExpress();
    }

    public synchronized double getTotal() {
        return getSubtotal() - discount + deliveryFee;
    }
    
    public void addDriverAssignmentObserver(
            DriverAssignmentObserver observer) {

        driverObservers.add(Objects.requireNonNull(observer));
    }

    public void removeDriverAssignmentObserver(
            DriverAssignmentObserver observer) {

        driverObservers.remove(observer);
    }
    

public synchronized OrderProcessingMode getProcessingMode() {
    return processingMode;
}

public synchronized void setProcessingMode(OrderProcessingMode mode) {
    Objects.requireNonNull(mode, "Processing mode cannot be null");

    if (processingMode != OrderProcessingMode.UNDECIDED) {
        throw new IllegalStateException("Processing mode already selected.");
    }

    if (status != OrderStatus.PENDING) {
        throw new IllegalStateException("Mode can only be selected for pending orders.");
    }

    if (mode == OrderProcessingMode.UNDECIDED) {
        throw new IllegalArgumentException("Choose Manual or Simulated.");
    }

    processingMode = mode;
}

public synchronized long getLastStatusChangeTime() {
    return lastStatusChangeTime;
}


public OrderType getOrderType() {
    return OrderType.STANDARD;
}

public java.time.LocalDateTime getScheduledDeliveryTime() {
    return null;
}

    
}