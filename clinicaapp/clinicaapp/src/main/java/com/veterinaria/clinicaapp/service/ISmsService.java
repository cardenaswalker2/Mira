package com.veterinaria.clinicaapp.service;

public interface ISmsService {
    void enviarSms(String para, String cuerpoMensaje);
}