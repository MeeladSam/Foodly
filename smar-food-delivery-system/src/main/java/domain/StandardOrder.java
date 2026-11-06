
package domain;

import java.util.List;

public class StandardOrder extends Order {

    public StandardOrder(int customerId, int restaurantId,
                         String address, double x, double y,
                         List<OrderItem> items) {

        super(customerId, restaurantId, address, x, y, items);
    }

    @Override
    public OrderType getOrderType() {
        return OrderType.STANDARD;
    }
}
