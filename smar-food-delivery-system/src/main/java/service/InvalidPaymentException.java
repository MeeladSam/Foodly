package service;

public class InvalidPaymentException extends InvalidOrderException {

    public InvalidPaymentException(String message) {
        super(message);
    }
}
