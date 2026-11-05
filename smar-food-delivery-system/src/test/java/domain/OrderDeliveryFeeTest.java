package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class OrderDeliveryFeeTest {

    private Order createOrder() {
        return new Order(1, 1, "Tulkarm", 2.0, 30.0,
                List.of(new OrderItem(1, "Beef Burger", 2, 25.0)));
    }

    @Test
    void newOrderHasNoFee() {
        Order order = createOrder();

        assertEquals(0.0, order.getDeliveryFee(), 0.001);
        assertEquals(50.0, order.getTotal(), 0.001);
    }

    @Test
    void totalIncludesDeliveryFee() {
        Order order = createOrder();
        order.setDeliveryFee(8.75);

        assertEquals(50.0, order.getSubtotal(), 0.001);
        assertEquals(58.75, order.getTotal(), 0.001);
    }

    @Test
    void invalidFeeIsRejected() {
        Order order = createOrder();

        assertThrows(IllegalArgumentException.class, () -> order.setDeliveryFee(-1));
        assertThrows(IllegalArgumentException.class, () -> order.setDeliveryFee(Double.NaN));
    }

    @Test
    void deliveredOrderFeeCannotChange() {
        Order order = createOrder();
        order.setDeliveryFee(5.0);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class, () -> order.setDeliveryFee(9.0));
        assertEquals(5.0, order.getDeliveryFee(), 0.001);
    }
}
