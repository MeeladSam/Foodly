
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

    @Test
    void onlyLifecycleStepsAreAccepted() {
        OrderStatus[] lifecycle = {
                OrderStatus.PENDING,
                OrderStatus.CONFIRMED,
                OrderStatus.PREPARING,
                OrderStatus.READY,
                OrderStatus.OUT_FOR_DELIVERY,
                OrderStatus.DELIVERED
        };

        for (int current = 0; current < lifecycle.length; current++) {
            for (OrderStatus next : OrderStatus.values()) {
                Order order = orderAt(lifecycle, current);
                OrderStatus from = order.getStatus();

                boolean expected = next == from
                        || (current + 1 < lifecycle.length && next == lifecycle[current + 1])
                        || (from == OrderStatus.PENDING && next == OrderStatus.CANCELLED);

                if (expected) {
                    assertDoesNotThrow(() -> order.setStatus(next), from + " -> " + next);
                } else {
                    assertThrows(IllegalStateException.class,
                            () -> order.setStatus(next), from + " -> " + next);
                }
            }
        }
    }

    @Test
    void deliveredOrderCannotChangeDriver() {
        Order order = deliveredOrder();

        assertThrows(IllegalStateException.class, () -> order.setAssignedDriverId(2));
        assertNull(order.getAssignedDriverId());
    }

    @Test
    void deliveredOrderKeepsItsDriver() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setAssignedDriverId(1);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);

        assertThrows(IllegalStateException.class, () -> order.setAssignedDriverId(3));
        assertThrows(IllegalStateException.class, () -> order.setAssignedDriverId(null));
        assertEquals(1, order.getAssignedDriverId());
    }

    @Test
    void cancelledOrderCannotGetDriver() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CANCELLED);

        assertThrows(IllegalStateException.class, () -> order.setAssignedDriverId(1));
    }

    @Test
    void deliveredOrderIsFinished() {
        assertFalse(createOrder().isFinished());
        assertTrue(deliveredOrder().isFinished());
    }

    @Test
    void rejectedChangeDoesNotNotifyObservers() {
        Order order = deliveredOrder();
        List<OrderStatus> seen = new java.util.ArrayList<>();
        order.addStatusObserver((o, oldStatus, newStatus) -> seen.add(newStatus));

        assertThrows(IllegalStateException.class, () -> order.setStatus(OrderStatus.CANCELLED));
        assertTrue(seen.isEmpty());
        assertEquals(OrderStatus.DELIVERED, order.getStatus());
    }

    private Order deliveredOrder() {
        Order order = createOrder();
        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
        order.setStatus(OrderStatus.DELIVERED);
        return order;
    }

    private Order orderAt(OrderStatus[] lifecycle, int index) {
        Order order = createOrder();
        for (int i = 1; i <= index; i++) {
            order.setStatus(lifecycle[i]);
        }
        return order;
    }
}
