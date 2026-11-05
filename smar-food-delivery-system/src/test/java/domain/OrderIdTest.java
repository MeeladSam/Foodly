package domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import persistence.InMemoryDatabase;
import persistence.OrderRepository;

class OrderIdTest {

    private Order createOrder() {
        return new Order(1, 1, "Tulkarm", 2.0, 30.0, List.of());
    }

    @Test
    void idCanBeSetOnce() {
        Order order = createOrder();
        order.setId(7);

        assertEquals(7, order.getId());
    }

    @Test
    void idCannotChangeAfterAssigned() {
        Order order = createOrder();
        order.setId(7);

        assertThrows(IllegalStateException.class, () -> order.setId(8));
        assertEquals(7, order.getId());
    }

    @Test
    void invalidIdIsRejected() {
        Order order = createOrder();

        assertThrows(IllegalArgumentException.class, () -> order.setId(0));
        assertThrows(IllegalArgumentException.class, () -> order.setId(-3));
        assertEquals(0, order.getId());
    }

    @Test
    void savedOrderCannotBeSavedAgain() {
        OrderRepository repository = new OrderRepository(new InMemoryDatabase());
        Order order = repository.save(createOrder());

        assertThrows(IllegalStateException.class, () -> repository.save(order));
        assertSame(order, repository.findById(order.getId()));
    }
}
