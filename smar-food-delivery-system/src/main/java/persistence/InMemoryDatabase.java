package persistence;



import domain.BicycleDriver;

import domain.CarDriver;

import domain.Driver;

import domain.DriverStatus;

import domain.ElectricVehicleDriver;

import domain.MotorcycleDriver;

import domain.MenuItem;

import domain.Order;
import domain.OrderItem;
import domain.OrderStatus;
import domain.PaymentMethod;

import domain.Payment;

import domain.Restaurant;

import domain.User;



import java.util.ArrayList;

import java.util.List;
import java.util.Random;



/**

 * Shared in-memory database.

 * Tests can create separate instances with sample data.

 */

public class InMemoryDatabase {



    private static final InMemoryDatabase shared = createShared();



    private final List<User> users = new ArrayList<>();

    private final List<Restaurant> restaurants = new ArrayList<>();

    private final List<MenuItem> menuItems = new ArrayList<>();

    private final List<Order> orders = new ArrayList<>();

    private final List<Driver> drivers = new ArrayList<>();

    private final List<Payment> payments = new ArrayList<>();



    private int nextOrderId = 1;

    private int nextPaymentId = 1;



    public InMemoryDatabase() {

        loadUsers();

        loadRestaurants();

        loadMenuItems();

        loadDrivers();

    }



    private static InMemoryDatabase createShared() {
        InMemoryDatabase db = new InMemoryDatabase();
        db.loadDemoCustomers();
        db.loadDemoOrdersAndPayments();
        return db;
    }

    private void loadDemoCustomers() {
        for (int i = 1; i <= 50; i++) {
            users.add(new User(1000 + i, "Demo Customer " + i,
                    "demo" + i + "@example.com", "demo_only", "Customer"));
        }
    }

    private void loadDemoOrdersAndPayments() {
        Random random = new Random(42);
        for (int i = 0; i < 200; i++) {
            Restaurant restaurant = restaurants.get(random.nextInt(restaurants.size()));
            List<MenuItem> available = new ArrayList<>();
            for (MenuItem item : menuItems) {
                if (item.getRestaurantId() == restaurant.getId() && item.isAvailable()) {
                    available.add(item);
                }
            }
            MenuItem menuItem = available.get(random.nextInt(available.size()));
            OrderItem orderItem = new OrderItem(menuItem.getId(), menuItem.getName(),
                    1 + random.nextInt(3), menuItem.getPrice());
            Order order = new Order(1001 + random.nextInt(50),
                    restaurant.getId(), "Demo Delivery Address",
                    2.0 + random.nextDouble(), 30.0 + random.nextDouble(),
                    List.of(orderItem));
            order.setId(nextOrderId());
            int group = i % 5;
            if (group >= 1) order.setStatus(OrderStatus.CONFIRMED);
            if (group >= 2) order.setStatus(OrderStatus.PREPARING);
            if (group >= 3) order.setStatus(OrderStatus.READY);
            if (group == 4) {
                order.setStatus(OrderStatus.OUT_FOR_DELIVERY);
                order.setStatus(OrderStatus.DELIVERED);
            }
            orders.add(order);
            if (group == 4) {
                Payment payment = new Payment(order.getId(), PaymentMethod.CASH,
                        order.getTotal(), order.getTotal());
                payment.setId(nextPaymentId());
                payment.markPaid();
                payments.add(payment);
            }
        }
    }

    public static InMemoryDatabase getShared() {

        return shared;

    }



    List<User> getUsers() {

        return users;

    }



    List<Restaurant> getRestaurants() {

        return restaurants;

    }



    List<MenuItem> getMenuItems() {

        return menuItems;

    }



    List<Order> getOrders() {

        return orders;

    }



    int nextOrderId() {

        return nextOrderId++;

    }



    List<Payment> getPayments() {

        return payments;

    }



    int nextPaymentId() {

        return nextPaymentId++;

    }



    List<Driver> getDrivers() {

        return drivers;

    }



    private void loadUsers() {

        users.add(new User(

                1, "Test User", "test@example.com",

                "test_hash", "Customer"));



        users.add(new User(

                2, "Test Manager", "manager@foodly.com",

                "123456", "Manager"));

    }



    private void loadDrivers() {

        drivers.add(new MotorcycleDriver(

                1, "Driver One", 2.0, 30.0,

                DriverStatus.AVAILABLE, 25.0));



        drivers.add(new CarDriver(

                2, "Driver Two", 3.0, 29.0,

                DriverStatus.AVAILABLE, 50.0));



        drivers.add(new CarDriver(

                3, "Driver Three", 22.0, 25.0,

                DriverStatus.AVAILABLE, 35.0));



        drivers.add(new MotorcycleDriver(

                4, "Driver Four", 25.0, 2.0,

                DriverStatus.AVAILABLE, 45.0));



        drivers.add(new ElectricVehicleDriver(

                5, "Driver Five", 26.0, 48.0,

                DriverStatus.BUSY, 30.0, 50.0));



        drivers.add(new BicycleDriver(

                6, "Driver Six", 4.0, 28.0,

                DriverStatus.AVAILABLE));



        drivers.add(new ElectricVehicleDriver(

                7, "Driver Seven", 4.5, 30.0,

                DriverStatus.AVAILABLE, 40.0));



        drivers.add(new BicycleDriver(

                8, "Driver Eight", 22.5, 25.5,

                DriverStatus.AVAILABLE));



        drivers.add(new MotorcycleDriver(

                9, "Driver Nine", 21.0, 24.0,

                DriverStatus.AVAILABLE));



        drivers.add(new ElectricVehicleDriver(

                10, "Driver Ten", 23.0, 26.0,

                DriverStatus.AVAILABLE, 3.0));



        drivers.add(new BicycleDriver(

                11, "Driver Eleven", 25.5, 2.5,

                DriverStatus.AVAILABLE));



        drivers.add(new CarDriver(

                12, "Driver Twelve", 24.0, 1.0,

                DriverStatus.AVAILABLE));



        drivers.add(new ElectricVehicleDriver(

                13, "Driver Thirteen", 26.0, 3.0,

                DriverStatus.AVAILABLE, 60.0));



        drivers.add(new BicycleDriver(

                14, "Driver Fourteen", 26.5, 48.5,

                DriverStatus.AVAILABLE));



        drivers.add(new MotorcycleDriver(

                15, "Driver Fifteen", 25.0, 47.0,

                DriverStatus.AVAILABLE));



        drivers.add(new CarDriver(

                16, "Driver Sixteen", 27.0, 49.0,

                DriverStatus.AVAILABLE));

    }



    private void loadRestaurants() {

        restaurants.add(new Restaurant(

                1, "Burger House", "Fresh burgers and fries",

                "Tulkarm", true, 2.0, 30.0, 8.0, 20.0));



        restaurants.add(new Restaurant(

                2, "Pizza Corner", "Italian pizza and pasta",

                "Nablus", true, 22.0, 25.0, 10.0, 30.0));



        restaurants.add(new Restaurant(

                3, "Chicken Spot", "Grilled and crispy chicken",

                "Ramallah", false, 24.0, 2.0, 10.0, 25.0));



        restaurants.add(new Restaurant(

                4, "Shawarma Station", "Fresh shawarma and Arabic meals",

                "Tulkarm", true, 1.0, 31.5, 6.0, 15.0));



        restaurants.add(new Restaurant(

                5, "Chicken Kingdom", "Crispy chicken and wings",

                "Nablus", true, 21.0, 26.5, 8.0, 25.0));



        restaurants.add(new Restaurant(

                6, "Pasta Garden", "Fresh Italian pasta and sauces",

                "Ramallah", true, 25.5, 1.0, 10.0, 30.0));



        restaurants.add(new Restaurant(

                7, "Falafel Corner", "Traditional Palestinian street food",

                "Tulkarm", true, 3.0, 29.0, 5.0, 10.0));



        restaurants.add(new Restaurant(

                8, "Grill Masters", "BBQ, kebabs and grilled meat",

                "Jenin", true, 26.0, 48.0, 12.0, 40.0));



        restaurants.add(new Restaurant(

                9, "Sweet Spot", "Desserts, waffles and milkshakes",

                "Nablus", true, 23.5, 24.0, 7.0, 15.0));



        restaurants.add(new Restaurant(

                10, "Sushi House", "Japanese sushi and Asian dishes",

                "Ramallah", true, 26.5, 3.0, 12.0, 35.0));

    }



    private void loadMenuItems() {

        menuItems.add(new MenuItem(1, 1, "Beef Burger", "Beef burger with cheese", 28.0, true));

        menuItems.add(new MenuItem(2, 1, "Chicken Burger", "Crispy chicken burger", 24.0, true));

        menuItems.add(new MenuItem(3, 1, "Double Burger", "Double beef burger", 38.0, false));



        menuItems.add(new MenuItem(4, 2, "Margherita Pizza", "Classic cheese pizza", 32.0, true));

        menuItems.add(new MenuItem(5, 2, "Pepperoni Pizza", "Pizza with pepperoni", 40.0, true));



        menuItems.add(new MenuItem(6, 3, "Grilled Chicken", "Grilled chicken meal", 42.0, true));



        menuItems.add(new MenuItem(7, 4, "Chicken Shawarma", "Chicken wrap with garlic sauce", 16.0, true));

        menuItems.add(new MenuItem(8, 4, "Beef Shawarma", "Beef wrap with tahini sauce", 20.0, true));

        menuItems.add(new MenuItem(9, 4, "Shawarma Meal", "Wrap, fries and a drink", 30.0, true));

        menuItems.add(new MenuItem(10, 4, "Arabic Shawarma", "Sliced shawarma with sides", 35.0, true));

        menuItems.add(new MenuItem(11, 4, "Shawarma Box", "Chicken shawarma with fries", 27.0, true));

        menuItems.add(new MenuItem(12, 4, "Family Shawarma", "Large sharing shawarma platter", 85.0, true));



        menuItems.add(new MenuItem(13, 5, "Crispy Chicken", "Crispy chicken pieces", 35.0, true));

        menuItems.add(new MenuItem(14, 5, "Chicken Wings", "Six spicy wings", 27.0, true));

        menuItems.add(new MenuItem(15, 5, "Chicken Strips", "Golden chicken strips", 26.0, true));

        menuItems.add(new MenuItem(16, 5, "Zinger Sandwich", "Spicy chicken sandwich", 23.0, true));

        menuItems.add(new MenuItem(17, 5, "Chicken Bucket", "Sharing fried chicken bucket", 75.0, true));

        menuItems.add(new MenuItem(18, 5, "Chicken Wrap", "Grilled chicken wrap", 22.0, true));



        menuItems.add(new MenuItem(19, 6, "Alfredo Pasta", "Creamy white sauce pasta", 35.0, true));

        menuItems.add(new MenuItem(20, 6, "Penne Arrabbiata", "Spicy tomato sauce pasta", 29.0, true));

        menuItems.add(new MenuItem(21, 6, "Chicken Pasta", "Pasta with grilled chicken", 39.0, true));

        menuItems.add(new MenuItem(22, 6, "Pesto Pasta", "Basil pesto and parmesan", 36.0, true));

        menuItems.add(new MenuItem(23, 6, "Lasagna", "Baked layered pasta", 42.0, true));

        menuItems.add(new MenuItem(24, 6, "Mac and Cheese", "Creamy baked macaroni", 30.0, true));



        menuItems.add(new MenuItem(25, 7, "Falafel Sandwich", "Falafel with salad and tahini", 7.0, true));

        menuItems.add(new MenuItem(26, 7, "Falafel Plate", "Falafel with vegetables", 15.0, true));

        menuItems.add(new MenuItem(27, 7, "Hummus Plate", "Fresh hummus with olive oil", 14.0, true));

        menuItems.add(new MenuItem(28, 7, "Foul Plate", "Traditional fava bean dish", 14.0, true));

        menuItems.add(new MenuItem(29, 7, "Falafel Combo", "Sandwich, fries and a drink", 19.0, true));

        menuItems.add(new MenuItem(30, 7, "Musabaha", "Warm chickpeas with tahini", 15.0, true));



        menuItems.add(new MenuItem(31, 8, "Kebab Plate", "Grilled kebab with rice", 45.0, true));

        menuItems.add(new MenuItem(32, 8, "Mixed Grill", "Selection of grilled meats", 70.0, true));

        menuItems.add(new MenuItem(33, 8, "Shish Tawook", "Grilled chicken skewers", 42.0, true));

        menuItems.add(new MenuItem(34, 8, "Lamb Chops", "Grilled lamb chops", 75.0, true));

        menuItems.add(new MenuItem(35, 8, "Grilled Kofta", "Kofta with vegetables", 43.0, true));

        menuItems.add(new MenuItem(36, 8, "BBQ Platter", "Family barbecue platter", 110.0, false));



        menuItems.add(new MenuItem(37, 9, "Chocolate Waffle", "Waffle with chocolate sauce", 23.0, true));

        menuItems.add(new MenuItem(38, 9, "Strawberry Crepe", "Crepe with fresh strawberries", 25.0, true));

        menuItems.add(new MenuItem(39, 9, "Cheesecake", "Classic creamy cheesecake", 22.0, true));

        menuItems.add(new MenuItem(40, 9, "Brownie", "Warm chocolate brownie", 18.0, true));

        menuItems.add(new MenuItem(41, 9, "Oreo Milkshake", "Milkshake with Oreo cookies", 22.0, true));

        menuItems.add(new MenuItem(42, 9, "Lotus Pancakes", "Pancakes with Lotus spread", 28.0, true));



        menuItems.add(new MenuItem(43, 10, "California Roll", "Crab-style sushi roll", 36.0, true));

        menuItems.add(new MenuItem(44, 10, "Salmon Roll", "Sushi roll with salmon", 44.0, true));

        menuItems.add(new MenuItem(45, 10, "Vegetable Roll", "Sushi roll with vegetables", 30.0, true));

        menuItems.add(new MenuItem(46, 10, "Shrimp Tempura", "Crispy shrimp sushi roll", 45.0, true));

        menuItems.add(new MenuItem(47, 10, "Sushi Combo", "Assorted sushi selection", 90.0, true));

        menuItems.add(new MenuItem(48, 10, "Dragon Roll", "Special sushi roll", 55.0, false));

    }

}
