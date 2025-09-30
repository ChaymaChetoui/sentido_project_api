package com.gestion.sentidoh.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromEmail;

    @Autowired
    public EmailService(JavaMailSender mailSender, 
                       @Value("${spring.mail.username}") String fromEmail) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
    }

    public void sendAccessNotification(String toEmail, String roomNumber, String clientName, String accessTime) {
        try {
            MimeMessage message = createDetailedAccessNotificationMessage(toEmail, roomNumber, clientName, accessTime);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Erreur lors de l'envoi de l'email", e);
        }
    }
    private MimeMessage createDetailedAccessNotificationMessage(String toEmail, String roomNumber, String clientName, String accessTime) 
            throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("🔒 Accès Détecté - Chambre " + roomNumber);
        helper.setText(buildDetailedEmailContent(roomNumber, clientName, accessTime), true);
        
        return message;
    }

 

    private String buildDetailedEmailContent(String roomNumber, String clientName, String accessTime) {
    return String.format(
        "<!DOCTYPE html>" +
        "<html>" +
        "<head>" +
        "    <meta charset=\"UTF-8\">" +
        "    <style>" +
        "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
        "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
        "        .header { color: #2E86AB; border-bottom: 2px solid #2E86AB; padding-bottom: 10px; }" +
        "        .content { background-color: #f8f9fa; padding: 20px; border-radius: 5px; margin: 20px 0; }" +
        "        .footer { color: #666; font-size: 14px; margin-top: 20px; }" +
        "    </style>" +
        "</head>" +
        "<body>" +
        "    <div class=\"container\">" +
        "        <div class=\"header\"><h2>🔒 Notification de Sécurité</h2></div>" +
        "        <p>Bonjour <strong>%s</strong>,</p>" +
        "        <p>Nous vous informons qu'une tentative d'accès à votre chambre a été détectée par notre système de sécurité.</p>" +
        "        <div class=\"content\">" +
        "            <h4>Détails de l'événement :</h4>" +
        "            <ul>" +
        "                <li><strong>Chambre concernée :</strong> %s</li>" +
        "                <li><strong>Type d'événement :</strong> %s</li>" +
        "                <li><strong>Date et heure :</strong> %s</li>" +
        "            </ul>" +
        "        </div>" +
        "        <div style=\"background-color: #fff3cd; padding: 15px; border-radius: 5px; margin: 20px 0;\">" +
        "            <h4 style=\"color: #856404; margin-top: 0;\">Actions recommandées :</h4>" +
        "            <ul>" +
        "                <li>Si cette tentative est légitime (vous ou un colocataire), aucune action n'est requise</li>" +
        "                <li>En cas de suspicion, veuillez contacter immédiatement la réception</li>" +
        "            </ul>" +
        "        </div>" +
        "        <p>Nous restons à votre disposition pour toute information complémentaire.</p>" +
        "        <div class=\"footer\">" +
        "            <p>Cordialement,<br>" +
        "            <strong>L'Équipe de Sécurité</strong><br>" +
        "            Sentido Bellevue Park<br>" +
        "            Téléphone : [+216 73 88 99 11]<br>" +
        "            Email : [sentido@gmail.com]</p>" +
        "        </div>" +
        "    </div>" +
        "</body>" +
        "</html>",
        clientName,          // 👤 Bonjour clientName
        roomNumber,          // 🛏️ Chambre concernée
        "Accès détecté",     // 📍 Type d'événement
        accessTime           // 🕒 Date et heure
    );
}
}