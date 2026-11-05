package service;

import domain.MenuItem;
import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.Payment;
import domain.PaymentMethod;
import domain.PriceQuote;
import domain.Restaurant;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import persistence.InMemoryDatabase;
import persistence.MenuItemRepository;
import persistence.OrderRepository;
import persistence.RestaurantRepository;

import java.util.concurrent.TimeUnit;

public class OrderService {

    private final InMemoryDatabase database;

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;

    private final DeliveryPolicy deliveryPolicy = new DeliveryPolicy();
    private final NotificationService notificationService;
    private final PricingService pricingService;
    private final PaymentService paymentService;

    private final OrderSimulationService simulationService;

    public OrderService() {
        this(InMemoryDatabase.getShared());
    }

    public OrderService(InMemoryDatabase database) {
        this(database, new PricingService());
    }

    public OrderService(InMemoryDatabase database, PricingService pricingService) {
        this(database, pricingService, new CashPaymentService(database));
    }

    public OrderService(InMemoryDatabase database, PricingService pricingService,
                        PaymentService paymentService) {
        this(database, pricingService, paymentService, 30, 10, TimeUnit.SECONDS);
    }

    public OrderService(InMemoryDatabase database, long confirmationDelay,
                        long stepDelay, TimeUnit timeUnit) {
        this(database, new PricingService(), new CashPaymentService(database),
                confirmationDelay, stepDelay, timeUnit);
    }

    public OrderService(InMemoryDatabase database, PricingService pricingService,
                        PaymentService paymentService, long confirmationDelay,
                        long stepDelay, TimeUnit timeUnit) {

        this.database = database;
        this.pricingService = pricingService;
        this.paymentService = paymentService;
        this.orderRepository = new OrderRepository(database);
        this.menuItemRepository = new MenuItemRepository(database);
        this.restaurantRepository = new RestaurantRepository(database);

        this.notificationService = NotificationService.forDatabase(database);

        this.simulationService = new OrderSimulationService(
                database, confirmationDelay, stepDelay, timeUnit);
    }

    public Order placeOrder(
            int customerId,
            int restaurantId,
            String deliveryAddress,
            double deliveryX,
            double deliveryY,
            Map<Integer, Integer> quantities)
            throws InvalidOrderException {

        return placeOrder(customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, quantities, false, null);
    }

    public Order placeOrder(
            int customerId,
            int restaurantId,
            String deliveryAddress,
            double deliveryX,
            double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express,
            String promoCode)
            throws InvalidOrderException {

        return createOrder(customerId, restaurantId, deliveryAddress, deliveryX, deliveryY,
                quantities, express, promoCode, PaymentMethod.CASH, null);
    }

    public Order placeOrder(
            int customerId,
            int restaurantId,
            String deliveryAddress,
            double deliveryX,
            double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express,
            String promoCode,
            PaymentMethod paymentMethod,
            double cashGiven)
            throws InvalidOrderException {

        return createOrder(customerId, restaurantId, deliveryAddress, deliveryX, deliveryY,
                quantities, express, promoCode, paymentMethod, cashGiven);
    }

    private Order createOrder(
            int customerId,
            int restaurantId,
            String deliveryAddress,
            double deliveryX,
            double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express,
            String promoCode,
            PaymentMethod paymentMethod,
            Double cashGiven)
            throws InvalidOrderException {

        Restaurant restaurant =
                restaurantRepository.findById(restaurantId);

        if (restaurant == null) {
            throw new InvalidOrderException(
                    "Restaurant not found.");
        }

        deliveryPolicy.checkRestaurantAndAddress(
                restaurant,
                deliveryAddress,
                deliveryX,
                deliveryY
        );

        if (quantities == null || quantities.isEmpty()) {
            throw new InvalidOrderException(
                    "Order must contain at least one item.");
        }

        List<OrderItem> items = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry :
                quantities.entrySet()) {

            items.add(createOrderItem(
                    restaurantId,
                    entry.getKey(),
                    entry.getValue()
            ));
        }

        Order order = new Order(
                customerId,
                restaurantId,
                deliveryAddress,
                deliveryX,
                deliveryY,
                items
        );

        deliveryPolicy.checkZoneAndMinimum(
                restaurant,
                deliveryX,
                deliveryY,
                order.getSubtotal()
        );

        order.applyPricing(pricingService.quote(restaurant, deliveryX, deliveryY,
                order.getSubtotal(), express, promoCode));

        double cash = cashGiven == null ? order.getTotal() : cashGiven;
        paymentService.validate(order, paymentMethod, cash);

        Order savedOrder;

        synchronized (database) {
            savedOrder = orderRepository.save(order);
            paymentService.processPayment(savedOrder, paymentMethod, cash);
        }

        savedOrder.addStatusObserver(new PaymentLifecycleObserver(paymentService));

        // Customer notifications
        savedOrder.addStatusObserver(notificationService);
        savedOrder.addDriverAssignmentObserver(notificationService);
        notificationService.notifyOrderPlaced(savedOrder);

        // Release driver after delivery
        savedOrder.addStatusObserver(
                new DriverLifecycleObserver(database)
        );

        // Start automatic order lifecycle
        simulationService.start(savedOrder);

        return savedOrder;
    }

    public PriceQuote quote(int restaurantId, double deliveryX, double deliveryY,
                            double subtotal) throws InvalidOrderException {
        return quote(restaurantId, deliveryX, deliveryY, subtotal, false, null);
    }

    public PriceQuote quote(int restaurantId, double deliveryX, double deliveryY,
                            double subtotal, boolean express, String promoCode)
            throws InvalidOrderException {

        Restaurant restaurant = restaurantRepository.findById(restaurantId);

        if (restaurant == null) {
            throw new InvalidOrderException("Restaurant not found.");
        }

        return pricingService.quote(restaurant, deliveryX, deliveryY, subtotal,
                express, promoCode);
    }

    public Payment getPayment(int orderId) {
        return paymentService.findPayment(orderId);
    }

    public Order findOrder(int orderId) {
        return orderRepository.findById(orderId);
    }

    public List<Order> getOrdersForCustomer(int customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order updateStatus(int orderId, OrderStatus newStatus) throws InvalidOrderException {
        synchronized (database) {
            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException("Order not found.");
            }

            if (newStatus == null) {
                throw new InvalidOrderException("Choose a status.");
            }

            if (order.getStatus() == OrderStatus.READY
                    && newStatus == OrderStatus.OUT_FOR_DELIVERY
                    && order.getAssignedDriverId() == null) {
                new DriverAssignmentService(database).assignBestDriver(
                        orderId, DriverAssignmentService.strategyFor(order));
            }

            try {
                order.setStatus(newStatus);
            } catch (IllegalStateException ex) {
                throw new InvalidOrderException(ex.getMessage());
            }

            return order;
        }
    }

    public Order cancelOrder(int orderId)
            throws InvalidOrderException {

        synchronized (database) {

            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException(
                        "Order not found.");
            }

            if (order.getStatus() == OrderStatus.CANCELLED) {
                throw new InvalidOrderException(
                        "Order is already cancelled.");
            }

            if (order.getStatus() != OrderStatus.PENDING) {
                throw new InvalidOrderException(
                        "Only pending orders can be cancelled.");
            }

            order.setStatus(OrderStatus.CANCELLED);

            return order;
        }
    }

    private OrderItem createOrderItem(
            int restaurantId,
            int menuItemId,
            Integer quantity)
            throws InvalidOrderException {

        MenuItem menuItem =
                menuItemRepository.findById(menuItemId);

        if (menuItem == null) {
            throw new InvalidOrderException(
                    "Menu item " + menuItemId + " does not exist.");
        }

        if (menuItem.getRestaurantId() != restaurantId) {
            throw new InvalidOrderException(
                    "'" + menuItem.getName()
                    + "' is not from this restaurant.");
        }

        if (!menuItem.isAvailable()) {
            throw new InvalidOrderException(
                    "'" + menuItem.getName()
                    + "' is not available.");
        }

        if (quantity == null || quantity <= 0) {
            throw new InvalidOrderException(
                    "Invalid quantity for '"
                    + menuItem.getName() + "'.");
        }

        return new OrderItem(
                menuItem.getId(),
                menuItem.getName(),
                quantity,
                menuItem.getPrice()
        );
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }
    
    
    
}
