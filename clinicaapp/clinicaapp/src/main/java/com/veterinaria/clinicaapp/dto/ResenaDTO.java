package com.veterinaria.clinicaapp.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ResenaDTO {
    private int calificacion;
    private String comentario;
    private String nombreUsuario;
    private LocalDateTime fecha;
}