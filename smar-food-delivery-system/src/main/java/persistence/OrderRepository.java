package persistence;

import domain.Order;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {

    private final InMemoryDatabase database;

    public OrderRepository(InMemoryDatabase database) {
        this.database = database;
    }

    public Order save(Order order) {
        order.setId(database.nextOrderId());
        database.getOrders().add(order);
        return order;
    }

    public List<Order> findAll() {
        return new ArrayList<>(database.getOrders());
    }

    public Order findById(int id) {
        for (Order order : database.getOrders()) {
            if (order.getId() == id) {
                return order;
            }
        }

        return null;
    }

    public List<Order> findByCustomerId(int customerId) {
        List<Order> orders = new ArrayList<>();

        for (Order order : database.getOrders()) {
            if (order.getCustomerId() == customerId) {
                orders.add(order);
            }
        }

        return orders;
    }
}
