/*
package ke.co.whatsappai.agentic.test;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

public class MailSendStandalone {

    public static void main(String[] args) {
        // 1. Configure the mail sender
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost("smtp.gmail.com");
        mailSender.setPort(587);
        mailSender.setUsername("semadavis@gmail.com"); // your Gmail
        mailSender.setPassword("fcum womq hxax ueex"); // App password

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.debug", "true"); // prints debug logs

        try {
            // 2. Prepare message
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo("muniudavies@gmail.com");       // recipient
            msg.setFrom("semadavis@gmail.com");   // must match username
            msg.setSubject("Test Mail");
            msg.setText("Hello! This is a standalone test.");

            // 3. Send
            mailSender.send(msg);
            System.out.println("Mail sent successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Failed to send mail: " + e.getMessage());
        }
    }
}
*/
