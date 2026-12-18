
package service;

import domain.ExpressOrder;
import domain.MenuItem;
import domain.Order;
import domain.OrderItem;
import domain.OrderProcessingMode;
import domain.OrderStatus;
import domain.Payment;
import domain.PaymentMethod;
import domain.PriceQuote;
import domain.Restaurant;
import domain.ScheduledOrder;
import domain.StandardOrder;
import persistence.InMemoryDatabase;
import persistence.MenuItemRepository;
import persistence.OrderRepository;
import persistence.RestaurantRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import domain.User;
import persistence.UserRepository;
public class OrderService {

    private final InMemoryDatabase database;
    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final DeliveryPolicy deliveryPolicy = new DeliveryPolicy();
    private final NotificationService notificationService;
    private final PricingService pricingService;
    private final PaymentService paymentService;
    private final TimeService timeService;
    private final OrderSimulationService simulationService;

    public OrderService() {
        this(InMemoryDatabase.getShared());
    }

    public OrderService(InMemoryDatabase database) {
        this(database, new PricingService());
    }

    public OrderService(InMemoryDatabase database,
                        PricingService pricingService) {
        this(database, pricingService,
                new CashPaymentService(database));
    }

    public OrderService(InMemoryDatabase database,
                        PricingService pricingService,
                        PaymentService paymentService) {
        this(database, pricingService, paymentService,
                5, TimeUnit.SECONDS);
    }

    public OrderService(InMemoryDatabase database,
                        long stepDelay, TimeUnit timeUnit) {
        this(database, new PricingService(),
                new CashPaymentService(database),
                stepDelay, timeUnit);
    }

    public OrderService(InMemoryDatabase database,
                        PricingService pricingService,
                        PaymentService paymentService,
                        long stepDelay, TimeUnit timeUnit) {
        this.database = database;
        this.pricingService = pricingService;
        this.paymentService = paymentService;
        this.timeService = pricingService.getTimeService();
        this.orderRepository = new OrderRepository(database);
        this.menuItemRepository = new MenuItemRepository(database);
        this.restaurantRepository = new RestaurantRepository(database);
        this.notificationService =
                NotificationService.forDatabase(database);
        this.simulationService =
                new OrderSimulationService(database, stepDelay, timeUnit);
    }

    public Order placeOrder(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            Map<Integer, Integer> quantities)
            throws InvalidOrderException {

        return placeOrder(customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, quantities, false, null);
    }

    public Order placeOrder(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express, String promoCode)
            throws InvalidOrderException {

        return createOrder(
                customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, quantities,
                express, promoCode, PaymentMethod.CASH, null);
    }

    public Order placeOrder(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express, String promoCode,
            PaymentMethod paymentMethod, double cashGiven)
            throws InvalidOrderException {

        return createOrder(
                customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, quantities,
                express, promoCode, paymentMethod, cashGiven);
    }

    // Scheduled orders may also use Express pricing.
    public Order placeOrder(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express, String promoCode,
            PaymentMethod paymentMethod, double cashGiven,
            LocalDateTime scheduledTime)
            throws InvalidOrderException {

        return createOrder(
                customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, quantities,
                express, promoCode, paymentMethod,
                cashGiven, scheduledTime);
    }

    private Order createOrder(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express, String promoCode,
            PaymentMethod paymentMethod, Double cashGiven)
            throws InvalidOrderException {

        return createOrder(
                customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, quantities,
                express, promoCode, paymentMethod,
                cashGiven, null);
    }

    private Order createOrder(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            Map<Integer, Integer> quantities,
            boolean express, String promoCode,
            PaymentMethod paymentMethod, Double cashGiven,
            LocalDateTime scheduledTime)
            throws InvalidOrderException {

        Restaurant restaurant =
                restaurantRepository.findById(restaurantId);

        if (restaurant == null) {
            throw new InvalidOrderException("Restaurant not found.");
        }

        deliveryPolicy.checkRestaurantAndAddress(
                restaurant, deliveryAddress, deliveryX, deliveryY);

        List<OrderItem> items = buildOrderItems(restaurantId, quantities);

        Order order = createOrderByType(customerId, restaurantId, deliveryAddress,
                deliveryX, deliveryY, items, express, scheduledTime);

        deliveryPolicy.checkZoneAndMinimum(
                restaurant, deliveryX, deliveryY, order.getSubtotal());

        order.applyPricing(pricingService.quote(
                restaurant, deliveryX, deliveryY,
                order.getSubtotal(), express, promoCode));

        double cash = cashGiven == null
                ? order.getTotal() : cashGiven;

        paymentService.validate(order, paymentMethod, cash);

        Order savedOrder;

        synchronized (database) {

            savedOrder = orderRepository.save(order);

            paymentService.processPayment(
                    savedOrder, paymentMethod, cash);

            registerOrderObservers(savedOrder);

            User customer =
                    new UserRepository(database).findById(customerId);

            String recipient =
                    customer == null ? null : customer.getEmail();

            notificationService.notifyOrderPlaced(savedOrder, recipient);        }

        return savedOrder;
    }

    private List<OrderItem> buildOrderItems(
            int restaurantId, Map<Integer, Integer> quantities)
            throws InvalidOrderException {

        if (quantities == null || quantities.isEmpty()) {
            throw new InvalidOrderException(
                    "Order must contain at least one item.");
        }

        List<OrderItem> items = new ArrayList<>();

        for (Map.Entry<Integer, Integer> entry
                : quantities.entrySet()) {
            items.add(createOrderItem(
                    restaurantId, entry.getKey(), entry.getValue()));
        }

        return items;
    }

    private Order createOrderByType(
            int customerId, int restaurantId,
            String deliveryAddress,
            double deliveryX, double deliveryY,
            List<OrderItem> items, boolean express,
            LocalDateTime scheduledTime)
            throws InvalidOrderException {

        Order order;

        if (scheduledTime != null) {

            LocalDateTime now = timeService.now();

            if (!scheduledTime.isAfter(now)
                    || scheduledTime.isAfter(now.plusHours(24))) {
                throw new InvalidOrderException(
                        "Scheduled order time must be within the next 24 hours.");
            }

            order = new ScheduledOrder(
                    customerId, restaurantId, deliveryAddress,
                    deliveryX, deliveryY, items, scheduledTime, now);

        } else if (express) {

            order = new ExpressOrder(
                    customerId, restaurantId, deliveryAddress,
                    deliveryX, deliveryY, items);

        } else {

            order = new StandardOrder(
                    customerId, restaurantId, deliveryAddress,
                    deliveryX, deliveryY, items);
        }

        return order;
    }

    private void registerOrderObservers(Order savedOrder) {
        savedOrder.addStatusObserver(
                new PaymentLifecycleObserver(paymentService));

        savedOrder.addStatusObserver(notificationService);
        savedOrder.addDriverAssignmentObserver(notificationService);

        savedOrder.addStatusObserver(
                new DriverLifecycleObserver(database));
    }

    public PriceQuote quote(
            int restaurantId, double deliveryX,
            double deliveryY, double subtotal)
            throws InvalidOrderException {

        return quote(restaurantId, deliveryX, deliveryY,
                subtotal, false, null);
    }

    public PriceQuote quote(
            int restaurantId, double deliveryX,
            double deliveryY, double subtotal,
            boolean express, String promoCode)
            throws InvalidOrderException {

        Restaurant restaurant =
                restaurantRepository.findById(restaurantId);

        if (restaurant == null) {
            throw new InvalidOrderException("Restaurant not found.");
        }

        return pricingService.quote(
                restaurant, deliveryX, deliveryY,
                subtotal, express, promoCode);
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

    // Future scheduled orders are hidden from managers.
    public List<Order> getManagerAvailableOrders() {

        List<Order> available = new ArrayList<>();
        LocalDateTime now = timeService.now();

        for (Order order : orderRepository.findAll()) {

            LocalDateTime scheduled =
                    order.getScheduledDeliveryTime();

            if (scheduled == null || !scheduled.isAfter(now)) {
                available.add(order);
            }
        }

        return available;
    }

    public Order selectProcessingMode(
            int orderId, OrderProcessingMode mode)
            throws InvalidOrderException {

        synchronized (database) {

            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException("Order not found.");
            }

            LocalDateTime scheduled =
                    order.getScheduledDeliveryTime();

            if (scheduled != null
                    && scheduled.isAfter(timeService.now())) {
                throw new InvalidOrderException(
                        "This order is scheduled for " + scheduled + ".");
            }

            if (mode == null
                    || mode == OrderProcessingMode.UNDECIDED) {
                throw new InvalidOrderException(
                        "Choose Manual or Simulated.");
            }

            try {
                order.setProcessingMode(mode);
                order.setStatus(OrderStatus.CONFIRMED);

            } catch (IllegalStateException
                    | IllegalArgumentException ex) {
                throw new InvalidOrderException(ex.getMessage());
            }

            if (mode == OrderProcessingMode.SIMULATED) {
                simulationService.start(order);
            }

            return order;
        }
    }

    public Order updateStatus(
            int orderId, OrderStatus newStatus)
            throws InvalidOrderException {

        synchronized (database) {

            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException("Order not found.");
            }

            if (newStatus == null) {
                throw new InvalidOrderException("Choose a status.");
            }

            if (order.getProcessingMode()
                    != OrderProcessingMode.MANUAL) {
                throw new InvalidOrderException(
                        "This order is not in Manual Mode.");
            }

            OrderStatus current = order.getStatus();

            boolean valid =
                    (current == OrderStatus.CONFIRMED
                            && newStatus == OrderStatus.PREPARING)
                    ||
                    (current == OrderStatus.PREPARING
                            && newStatus == OrderStatus.READY);

            if (!valid) {
                throw new InvalidOrderException(
                        "Manager cannot perform this transition.");
            }

            long elapsed = System.nanoTime()
                    - order.getLastStatusChangeTime();

            if (elapsed < simulationService.getStepDelayNanos()) {
                throw new InvalidOrderException(
                        "Please wait before moving to the next stage.");
            }

            try {
                order.setStatus(newStatus);

            } catch (IllegalStateException ex) {
                throw new InvalidOrderException(ex.getMessage());
            }

            if (newStatus == OrderStatus.READY) {
                simulationService.startDeliveryAfterReady(order);
            }

            return order;
        }
    }

    public Order cancelOrder(int orderId)
            throws InvalidOrderException {

        synchronized (database) {

            Order order = orderRepository.findById(orderId);

            if (order == null) {
                throw new InvalidOrderException("Order not found.");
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
            int restaurantId, int menuItemId, Integer quantity)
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
                    "'" + menuItem.getName() + "' is not available.");
        }

        if (quantity == null || quantity <= 0) {
            throw new InvalidOrderException(
                    "Invalid quantity for '" + menuItem.getName() + "'.");
        }

        return new OrderItem(
                menuItem.getId(),
                menuItem.getName(),
                quantity,
                menuItem.getPrice());
    }

    public long getStepDelayNanos() {
        return simulationService.getStepDelayNanos();
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }
}
