package com.veterinaria.clinicaapp.service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import java.math.BigDecimal;

public interface IStripeService {
    PaymentIntent createPaymentIntent(BigDecimal amount) throws StripeException;
}