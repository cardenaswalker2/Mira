package com.veterinaria.clinicaapp.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements IEmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void enviarCorreoConAdjunto(String para, String asunto, String cuerpo, String nombreAdjunto, byte[] adjuntoBytes) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true);
        helper.setTo(para);
        helper.setSubject(asunto);
        helper.setText(cuerpo, true); // true = el cuerpo es HTML
        helper.addAttachment(nombreAdjunto, new ByteArrayResource(adjuntoBytes));
        mailSender.send(message);
    }

    @Override
    public void enviarCorreoSimple(String para, String asunto, String cuerpo) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false);
        helper.setTo(para);
        helper.setSubject(asunto);
        helper.setText(cuerpo, true); // true = el cuerpo es HTML
        mailSender.send(message);
    }
}