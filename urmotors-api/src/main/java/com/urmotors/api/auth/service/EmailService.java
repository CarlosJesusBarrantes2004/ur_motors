package com.urmotors.api.auth.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;
    private final String fromEmail;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromEmail
    ) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    public void sendPasswordSetupEmail(String to, String resetUrl) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Configura tu contraseña de URMotors");
        message.setText("""
                Hola,
                
                Se creó una cuenta para ti en URMotors.
                
                Usa el siguiente enlace para definir tu contraseña:
                %s
                
                El enlace expira en 30 minutos.
                
                Si no solicitaste esta cuenta, ignora este mensaje.
                """.formatted(resetUrl));

        mailSender.send(message);
    }
}
