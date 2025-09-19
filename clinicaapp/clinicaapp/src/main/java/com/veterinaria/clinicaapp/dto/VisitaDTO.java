package com.veterinaria.clinicaapp.dto;

import com.veterinaria.clinicaapp.model.Visita;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class VisitaDTO {
    // Datos de la Visita
    private String id;
    private LocalDate fechaVisita;
    private String motivoConsulta;
    private String diagnostico;
    
    // Datos de la Factura
    private List<Visita.ItemFactura> items;
    private BigDecimal totalPagado;
    private String estadoPago;
    
    // Datos Relacionados
    private String nombreMascota;
}