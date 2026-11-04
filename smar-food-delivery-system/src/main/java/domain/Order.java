package domain;

import java.util.List;

public class Order {

    private int id;
    private final int customerId;
    private final int restaurantId;
    private final String deliveryAddress;
    private final double deliveryX;
    private final double deliveryY;
    private final List<OrderItem> items;

    private OrderStatus status;

    // Sprint 3 - Assigned delivery driver
    private Integer assignedDriverId;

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

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public Integer getAssignedDriverId() {
        return assignedDriverId;
    }

    public void setAssignedDriverId(Integer assignedDriverId) {
        this.assignedDriverId = assignedDriverId;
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
}