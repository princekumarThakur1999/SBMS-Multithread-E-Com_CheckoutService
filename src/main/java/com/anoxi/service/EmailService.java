package com.anoxi.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender; // configure for real SMTP, or mock bean for dev

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromEmail;

    @Async("ioExecutor")
    public void sendOrderConfirmed(String to, String orderNumber) {

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper mimeMessageHelper = new MimeMessageHelper(mimeMessage);

            mimeMessageHelper.setFrom(fromEmail);
            mimeMessageHelper.setTo(to);
            mimeMessageHelper.setSubject("Your order is confirmed");
            mimeMessageHelper.setText("Thanks! Your order " + orderNumber + " is confirmed.");

            mailSender.send(mimeMessage);
        }catch (MailException | MessagingException e){
            e.printStackTrace();
            throw new RuntimeException("SMTP failed");
        }
    }
}