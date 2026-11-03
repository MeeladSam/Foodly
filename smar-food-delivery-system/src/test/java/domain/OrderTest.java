package domain;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class OrderTest {

    @Test
    void testLineTotal() {
        OrderItem item = new OrderItem(1, "Beef Burger", 3, 25.0);

        assertEquals(75.0, item.getLineTotal(), 0.001);
    }

    @Test
    void testSubtotalAndTotal() {
        Order order = new Order(1, 1, "Tulkarm", 2.0, 30.0, List.of(
                new OrderItem(1, "Beef Burger", 2, 25.0),
                new OrderItem(2, "Chicken Burger", 1, 22.0)));

        assertEquals(72.0, order.getSubtotal(), 0.001);
        assertEquals(72.0, order.getTotal(), 0.001);
    }

    @Test
    void testNewOrderIsPending() {
        Order order = new Order(1, 1, "Tulkarm", 2.0, 30.0,
                List.of(new OrderItem(1, "Beef Burger", 1, 25.0)));

        assertEquals(OrderStatus.PENDING, order.getStatus());
    }

    @Test
    void testItemsCannotBeChangedAfterCreation() {
        Order order = new Order(1, 1, "Tulkarm", 2.0, 30.0,
                List.of(new OrderItem(1, "Beef Burger", 1, 25.0)));

        assertThrows(UnsupportedOperationException.class,
                () -> order.getItems().add(new OrderItem(2, "Chicken Burger", 1, 22.0)));
    }
}
