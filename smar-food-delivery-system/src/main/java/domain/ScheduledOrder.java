
package domain;

import java.time.LocalDateTime;
import java.util.List;

public class ScheduledOrder extends Order {

    private final LocalDateTime scheduledDeliveryTime;

    public ScheduledOrder(int customerId, int restaurantId,
                          String address, double x, double y,
                          List<OrderItem> items,
                          LocalDateTime scheduledDeliveryTime,
                          LocalDateTime now) {

        super(customerId, restaurantId, address, x, y, items);

        if (scheduledDeliveryTime == null || now == null
                || !scheduledDeliveryTime.isAfter(now)) {
            throw new IllegalArgumentException(
                    "Scheduled time must be in the future.");
        }

        this.scheduledDeliveryTime = scheduledDeliveryTime;
    }

    @Override
    public OrderType getOrderType() {
        return OrderType.SCHEDULED;
    }

    @Override
    public LocalDateTime getScheduledDeliveryTime() {
        return scheduledDeliveryTime;
    }
}
