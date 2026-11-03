package persistence;

import domain.Order;
import domain.OrderItem;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class OrderRepositoryTest {

    private Order sampleOrder() {
        return new Order(1, 1, "Tulkarm", 2.0, 30.0,
                List.of(new OrderItem(1, "Beef Burger", 1, 25.0)));
    }

    @Test
    void testSaveAssignsIncreasingIds() {
        OrderRepository repo = new OrderRepository(new InMemoryDatabase());

        Order first = repo.save(sampleOrder());
        Order second = repo.save(sampleOrder());

        assertEquals(1, first.getId());
        assertEquals(2, second.getId());
    }

    @Test
    void testFindByIdReturnsSavedOrder() {
        OrderRepository repo = new OrderRepository(new InMemoryDatabase());

        Order saved = repo.save(sampleOrder());

        assertSame(saved, repo.findById(saved.getId()));
    }

    @Test
    void testFindByIdUnknownOrder() {
        OrderRepository repo = new OrderRepository(new InMemoryDatabase());

        assertNull(repo.findById(999));
    }
}
