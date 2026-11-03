package persistence;

import domain.Order;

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

    public Order findById(int id) {
        for (Order order : database.getOrders()) {
            if (order.getId() == id) {
                return order;
            }
        }

        return null;
    }
}
