package com.methi.audio.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Send OTP verification email
    public void sendOtp(String email, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("OTP Verification");

        message.setText(
                "Your OTP is: " + otp +
                        "\nValid for 10 minutes."
        );

        mailSender.send(message);
    }

    // Send purchase confirmation email after successful payment
    public void sendPurchaseConfirmation(String email, String userName, String bookTitles, Double amount, String orderId) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("Purchase Confirmation - Order #" + orderId);

        message.setText(
                "Dear " + userName + ",\n\n" +
                "Thank you for your purchase!\n\n" +
                "Order Details:\n" +
                "Order ID: " + orderId + "\n" +
                "Books: " + bookTitles + "\n" +
                "Amount Paid: ₹" + amount + "\n\n" +
                "Your books are now available in your library.\n" +
                "You can start reading immediately.\n\n" +
                "If you have any issues, please contact our support team.\n\n" +
                "Happy Reading!\n" +
                "Audio Books Team"
        );

        mailSender.send(message);
    }
}
