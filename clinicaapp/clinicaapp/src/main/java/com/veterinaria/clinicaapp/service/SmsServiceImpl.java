package com.veterinaria.clinicaapp.service;

import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SmsServiceImpl implements ISmsService {

    @Value("${twilio.account.sid}")
    private String accountSid;
    @Value("${twilio.auth.token}")
    private String authToken;
    @Value("${twilio.phone.number}")
    private String fromPhoneNumber;

    @PostConstruct
    public void init() {
        Twilio.init(accountSid, authToken);
    }

    @Override
    public void enviarSms(String para, String cuerpoMensaje) {
        try {
            Message.creator(
                new PhoneNumber(para),
                new PhoneNumber(fromPhoneNumber),
                cuerpoMensaje
            ).create();
        } catch (Exception e) {
            // En una app real, aquí se usaría un logger
            System.err.println("Error enviando SMS a " + para + ": " + e.getMessage());
        }
    }
}