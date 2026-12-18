package service;

public interface EmailSender {

    boolean sendEmail(
            String to,
            String subject,
            String body);
}