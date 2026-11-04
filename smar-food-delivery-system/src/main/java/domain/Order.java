package domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import observer.OrderStatusObserver;
import observer.DriverAssignmentObserver;

public class Order {

    private int id;
    private final int customerId;
    private final int restaurantId;
    private final String deliveryAddress;
    private final double deliveryX;
    private final double deliveryY;
    private final List<OrderItem> items;
    private final List<DriverAssignmentObserver> driverObservers = new ArrayList<>();

    private OrderStatus status;
    private Integer assignedDriverId;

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

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public OrderStatus getStatus() {
        return status;
    }


public synchronized void setStatus(OrderStatus newStatus) {
    Objects.requireNonNull(newStatus, "Order status cannot be null");

    if (this.status == newStatus) {
        return;
    }

    if (!isValidTransition(this.status, newStatus)) {
        throw new IllegalStateException(
                "Invalid order status transition: "
                + this.status + " -> " + newStatus
        );
    }

    OrderStatus oldStatus = this.status;
    this.status = newStatus;

    for (OrderStatusObserver observer : List.copyOf(observers)) {
        observer.onStatusChanged(this, oldStatus, newStatus);
    }
}

private boolean isValidTransition(
        OrderStatus current,
        OrderStatus next) {

    switch (current) {
        case PENDING:
            return next == OrderStatus.CONFIRMED
                    || next == OrderStatus.CANCELLED;

        case CONFIRMED:
            return next == OrderStatus.PREPARING;

        case PREPARING:
            return next == OrderStatus.READY;

        case READY:
            return next == OrderStatus.OUT_FOR_DELIVERY;

        case OUT_FOR_DELIVERY:
            return next == OrderStatus.DELIVERED;

        case DELIVERED:
        case CANCELLED:
            return false;

        default:
            return false;
    }
}

    public Integer getAssignedDriverId() {
        return assignedDriverId;
    }

    public void setAssignedDriverId(Integer assignedDriverId) {

        if (Objects.equals(this.assignedDriverId, assignedDriverId)) {
            return;
        }

        this.assignedDriverId = assignedDriverId;

        if (assignedDriverId != null) {
            for (DriverAssignmentObserver observer :
                    List.copyOf(driverObservers)) {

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

    public double getSubtotal() {
        double subtotal = 0;

        for (OrderItem item : items) {
            subtotal += item.getLineTotal();
        }

        return subtotal;
    }

    public double getTotal() {
        return getSubtotal();
    }
    
    public void addDriverAssignmentObserver(
            DriverAssignmentObserver observer) {

        driverObservers.add(Objects.requireNonNull(observer));
    }

    public void removeDriverAssignmentObserver(
            DriverAssignmentObserver observer) {

        driverObservers.remove(observer);
    }
    
}