package com.veterinaria.clinicaapp.service;

import jakarta.mail.MessagingException;

public interface IEmailService {
    void enviarCorreoConAdjunto(String para, String asunto, String cuerpo, String nombreAdjunto, byte[] adjuntoBytes) throws MessagingException;
    void enviarCorreoSimple(String para, String asunto, String cuerpo) throws MessagingException;
}