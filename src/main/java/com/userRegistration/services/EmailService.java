package com.userRegistration.services;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Async
    public void sendOrderConfirmation(String to, String orderId, double amount) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject("Bivela - Order Confirmation");
            
            String htmlContent = "<h1>Thank you for your order!</h1>"
                    + "<p>Order ID: <strong>" + orderId + "</strong></p>"
                    + "<p>Amount: <strong>INR " + amount + "</strong></p>"
                    + "<p>We will notify you when your order is shipped.</p>";
            
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send email: " + e.getMessage());
        }
    }

    @Async
    public void sendVerificationEmail(String to, String token) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject("Bivela - Account Verification");
            
            String verificationLink = "http://localhost:8084/api/auth/verify?token=" + token;
            
            String htmlContent = "<h1>Welcome to Bivela!</h1>"
                    + "<p>Please click the link below to verify your account:</p>"
                    + "<p><a href=\"" + verificationLink + "\">Verify My Account</a></p>"
                    + "<p>If you did not create an account, please ignore this email.</p>";
            
            helper.setText(htmlContent, true);
            
            System.out.println("VERIFICATION LINK: " + verificationLink);
            
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send verification email: " + e.getMessage());
            System.out.println("COULD NOT SEND EMAIL, BUT YOU CAN VERIFY USING THIS LINK: " + "http://localhost:8084/api/auth/verify?token=" + token);
        }
    }

    @Async
    public void sendStatusUpdateEmail(String to, String orderId, String newStatus) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject("Bivela - Order Status Update");
            
            String htmlContent = "<h1>Order Status Update</h1>"
                    + "<p>Your order <strong>" + orderId + "</strong> status has been updated to: <strong>" + newStatus + "</strong></p>"
                    + "<p>Thank you for shopping with Bivela!</p>";
            
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send status update email: " + e.getMessage());
        }
    }

    @Async
    public void sendCustomRequestStatusEmail(String to, Long requestId, String newStatus) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setTo(to);
            helper.setSubject("Bivela - Custom Request Status Update");
            
            String htmlContent = "<h1>Custom Request Update</h1>"
                    + "<p>Your custom product request (#" + requestId + ") status has been updated to: <strong>" + newStatus + "</strong></p>"
                    + "<p>Our team is working on bringing your vision to life.</p>";
            
            helper.setText(htmlContent, true);
            
            mailSender.send(message);
        } catch (Exception e) {
            System.err.println("Failed to send custom request status email: " + e.getMessage());
        }
    }
}
