package com.veterinaria.clinicaapp.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ServicioDTO {
    private String id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
}