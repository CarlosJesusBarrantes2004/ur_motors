package com.urmotors.api.auth.service;

import com.urmotors.api.common.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final JavaMailSender mailSender;
    private final AppProperties appProperties;

    public void sendPasswordResetEmail(String to, String resetUrl) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(appProperties.mail().from());
        message.setTo(to);
        message.setSubject("Configura tu contraseña de URMotors");
        message.setText("""
                Hola,
                
                Se creó una cuenta para ti en URMotors.
                
                Usa el siguiente enlace para definir tu contraseña:
                %s
                
                El enlace expira en 30 minutos.
                
                Si no solicitaste esta cuenta, ignora este mensaje.
                """
                .formatted(resetUrl)
        );

        mailSender.send(message);
    }
}
