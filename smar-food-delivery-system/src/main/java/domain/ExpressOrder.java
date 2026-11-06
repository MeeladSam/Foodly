
package domain;

import java.util.List;

public class ExpressOrder extends Order {

    public ExpressOrder(int customerId, int restaurantId,
                        String address, double x, double y,
                        List<OrderItem> items) {

        super(customerId, restaurantId, address, x, y, items);
    }

    @Override
    public OrderType getOrderType() {
        return OrderType.EXPRESS;
    }

    @Override
    public boolean isExpress() {
        return true;
    }
}
