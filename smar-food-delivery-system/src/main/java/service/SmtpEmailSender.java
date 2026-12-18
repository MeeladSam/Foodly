package service;

import java.util.Properties;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class SmtpEmailSender implements EmailSender {

    private static final System.Logger LOGGER =
            System.getLogger(SmtpEmailSender.class.getName());

    private final String username;
    private final String password;
    private final String allowedRecipient;

    public SmtpEmailSender(
            String username,
            String password,
            String allowedRecipient) {

        this.username = username;
        this.password = password;
        this.allowedRecipient = allowedRecipient;
    }

    public static EmailSender fromEnvironment() {

        if (!Boolean.getBoolean("foodly.email.enabled")) {
            return null;
        }

        String username =
                System.getenv("FOODLY_SMTP_USER");

        String password =
                System.getenv("FOODLY_SMTP_PASSWORD");

        String recipient =
                System.getenv("FOODLY_EMAIL_TEST_RECIPIENT");

        if (username == null || username.isBlank()
                || password == null || password.isBlank()
                || recipient == null || recipient.isBlank()) {

            LOGGER.log(System.Logger.Level.WARNING,
                    "Foodly email configuration is incomplete.");

            return null;
        }

        return new SmtpEmailSender(
                username.trim(),
                password.replace(" ", ""),
                recipient.trim());
    }

    @Override
    public boolean sendEmail(
            String to,
            String subject,
            String body) {

    	if (to == null || to.isBlank() || !allowedRecipient.equalsIgnoreCase(to)) {
    	    return false;
    	}
        Properties properties = new Properties();

        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.starttls.required", "true");
        properties.put("mail.smtp.ssl.checkserveridentity", "true");

        properties.put("mail.smtp.connectiontimeout", "10000");
        properties.put("mail.smtp.timeout", "10000");
        properties.put("mail.smtp.writetimeout", "10000");

        Session session = Session.getInstance(properties);

        try {

            InternetAddress recipient =
                    new InternetAddress(to, true);

            recipient.validate();

            if (recipient.isGroup()) {
                return false;
            }

            MimeMessage message = new MimeMessage(session);

            message.setFrom(new InternetAddress(username, true));

            message.setRecipient(
                    Message.RecipientType.TO,
                    recipient);

            message.setSubject(subject, "UTF-8");
            message.setText(body, "UTF-8");

            Transport.send(message, username, password);

            return true;

        } catch (MessagingException ex) {

            LOGGER.log(System.Logger.Level.WARNING,
                    "SMTP delivery failed: "
                    + ex.getClass().getSimpleName());

            return false;
        }
    }
}