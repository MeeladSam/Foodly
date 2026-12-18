package service;

import domain.Order;
import domain.OrderStatus;

import persistence.InMemoryDatabase;
import persistence.UserRepository;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailNotificationsTest {

    private static final String EMAIL = "customer@example.com";

    @Test
    void registrationSendsWelcomeEmail() {

        EmailSender sender = mock(EmailSender.class);

        when(sender.sendEmail(
                anyString(), anyString(), anyString()))
                .thenReturn(true);

        NotificationService notifications =
                new NotificationService(sender);

        AuthService auth = new AuthService(
                new UserRepository(new InMemoryDatabase()),
                notifications);

        auth.registerCustomer(
                "Customer", EMAIL, "password123");

        verify(sender, times(1)).sendEmail(
                eq(EMAIL),
                eq("Welcome to Foodly!"),
                anyString());
    }

    @Test
    void invalidRegistrationDoesNotSendEmail() {

        EmailSender sender = mock(EmailSender.class);

        NotificationService notifications =
                new NotificationService(sender);

        AuthService auth = new AuthService(
                new UserRepository(new InMemoryDatabase()),
                notifications);

        assertThrows(
                IllegalArgumentException.class,
                () -> auth.registerCustomer(
                        "Customer", "invalid-email", "password123"));

        verifyNoInteractions(sender);
    }

    @Test
    void placedOrderSendsEmail() {

        EmailSender sender = mock(EmailSender.class);

        when(sender.sendEmail(
                anyString(), anyString(), anyString()))
                .thenReturn(true);

        NotificationService notifications =
                new NotificationService(sender);

        Order order = createOrder();

        notifications.notifyOrderPlaced(order, EMAIL);

        verify(sender, times(1)).sendEmail(
                eq(EMAIL),
                eq("Foodly - Order #100 Received"),
                anyString());

        assertEquals(1, notifications.getMessages().size());
    }

    @Test
    void deliveredOrderSendsEmail() {

        EmailSender sender = mock(EmailSender.class);

        when(sender.sendEmail(
                anyString(), anyString(), anyString()))
                .thenReturn(true);

        NotificationService notifications =
                new NotificationService(sender);

        Order order = createOrder();

        notifications.notifyOrderPlaced(order, EMAIL);

        order.setStatus(OrderStatus.CONFIRMED);
        order.setStatus(OrderStatus.PREPARING);
        order.setStatus(OrderStatus.READY);
        order.setStatus(OrderStatus.OUT_FOR_DELIVERY);

        verify(sender, never()).sendEmail(
                eq(EMAIL),
                eq("Foodly - Order #100 Delivered"),
                anyString());

        order.setStatus(OrderStatus.DELIVERED);

        verify(sender, times(1)).sendEmail(
                eq(EMAIL),
                eq("Foodly - Order #100 Delivered"),
                anyString());

        verifyNoMoreInteractionsAfterReceivedAndDelivered(sender);
    }

    @Test
    void smtpRejectsUnauthorizedRecipient() {

        EmailSender sender = new SmtpEmailSender(
                "sender@example.com",
                "unused-test-password",
                EMAIL);

        assertFalse(sender.sendEmail(
                "unauthorized@example.com",
                "Test",
                "Test body"));
    }

    private Order createOrder() {

        Order order = new Order(
                1,
                1,
                "Tulkarm",
                2.0,
                30.0,
                List.of());

        order.setId(100);

        return order;
    }

    private void verifyNoMoreInteractionsAfterReceivedAndDelivered(
            EmailSender sender) {

        verify(sender, times(1)).sendEmail(
                eq(EMAIL),
                eq("Foodly - Order #100 Received"),
                anyString());

        verifyNoMoreInteractions(sender);
    }
}