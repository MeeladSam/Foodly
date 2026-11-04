
package domain;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTransitionTest {

    private Order createOrder() {
        return new Order(
                1, 1, "Tulkarm",
                2.0, 30.0,
                List.of()
        );
    }

    @Test
    void validLifecycleIsAccepted() {
        Order order = createOrder();

        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);

        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void pendingOrderCanBeCancelled() {
        Order order = createOrder();

        order.setStatus(OrderStatus.CANCELLED);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void confirmedOrderCannotBeCancelled() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CONFIRMED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(OrderStatus.CANCELLED)
        );
    }

    @Test
    void cannotSkipStatuses() {
        Order order = createOrder();

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(OrderStatus.DELIVERED)
        );
    }

    @Test
    void deliveredOrderCannotRestart() {
        Order order = createOrder();

        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(OrderStatus.PENDING)
        );
    }

    @Test
    void cancelledOrderCannotRestart() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CANCELLED);

        assertThrows(
                IllegalStateException.class,
                () -> order.setStatus(OrderStatus.CONFIRMED)
        );
    }

    @Test
    void sameStatusIsAllowed() {
        Order order = createOrder();

        assertDoesNotThrow(
                () -> order.setStatus(OrderStatus.PENDING)
        );
    }
}
