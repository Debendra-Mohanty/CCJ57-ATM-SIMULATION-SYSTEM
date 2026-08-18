import java.io.File;
import java.util.*;
import javax.mail.*;
import javax.mail.internet.*;
import javax.activation.*;
import javax.swing.*;

/**
 * EmailService class represents a utility for sending emails using SMTP protocol.
 */
class EmailService extends JDialog {

    private final String username;
    private final String password;
    private Properties properties;
    private final Session emailSession;

    /**
     * Default constructor with safe fallback to avoid invalid placeholders.
     */
    public EmailService() {
        this("devaadyasha@gmail.com", "xephalkvwekuqqpb"); // Replace with valid credentials
    }

    /**
     * Constructor with custom email credentials.
     */
    public EmailService(String username, String password) {
        if (isValidEmail(username)) {
            throw new IllegalArgumentException("Invalid email address: " + username);
        }

        this.username = username.trim();
        this.password = password;
        configureProperties();
        this.emailSession = getSession();
    }

    private void configureProperties() {
        this.properties = new Properties();
        properties.put("mail.smtp.host", "smtp.gmail.com");
        properties.put("mail.smtp.port", "465");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.socketFactory.port", "465");
        properties.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
    }

    private Session getSession() {
        return Session.getInstance(properties, new javax.mail.Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    public void sendEmail(String recipients, String subject, String body, List<String> attachments, boolean html) {
        if (isValidEmail(recipients)) {
            JOptionPane.showMessageDialog(null, "Invalid recipient email address.");
            return;
        }

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                try {
                    Message message = new MimeMessage(emailSession);
                    message.setFrom(new InternetAddress(username));
                    message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipients.trim()));
                    message.setSubject(subject);

                    MimeBodyPart messageBodyPart = new MimeBodyPart();
                    if (html) {
                        messageBodyPart.setContent(body, "text/html");
                    } else {
                        messageBodyPart.setText(body);
                    }

                    Multipart multipart = new MimeMultipart();
                    multipart.addBodyPart(messageBodyPart);

                    if (attachments != null && !attachments.isEmpty()) {
                        for (String filePath : attachments) {
                            MimeBodyPart attachmentPart = new MimeBodyPart();
                            DataSource source = new FileDataSource(filePath);
                            attachmentPart.setDataHandler(new DataHandler(source));
                            attachmentPart.setFileName(new File(filePath).getName());
                            multipart.addBodyPart(attachmentPart);
                        }
                    }

                    message.setContent(multipart);
                    Transport.send(message);

                    JOptionPane.showMessageDialog(null, "Email sent successfully!");

                } catch (MessagingException e) {
                    JOptionPane.showMessageDialog(null, "Email sending failed: " + e.getMessage());
                    e.printStackTrace();
                }
                return null;
            }
        };

        worker.execute();
    }

    /**
     * Simple email format validator.
     */
    private boolean isValidEmail(String email) {
        return email == null || !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }
}
