package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Document(collection = "visitas")
@Data
@NoArgsConstructor
public class Visita {
    @Id
    private String id;
    private String citaId;
    private String mascotaId;
    private String clinicaId;
    private LocalDate fechaVisita;
    private String motivoConsulta;
    private Double pesoKg;
    private Double temperaturaC;
    private String diagnostico;
    private String tratamientoRealizado;
    private String medicamentosPrescritos;
    private String notasAdicionales;
    private LocalDate proximaCitaRecomendada;

    // Campos de facturación
    private List<ItemFactura> items;
    private BigDecimal totalPagado;
    private String estadoPago; // PENDIENTE, PAGADO
    private String stripePaymentIntentId;

    @Data
    @NoArgsConstructor
    public static class ItemFactura {
        private String servicioId;
        private String nombreServicio;
        private int cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;
    }
}