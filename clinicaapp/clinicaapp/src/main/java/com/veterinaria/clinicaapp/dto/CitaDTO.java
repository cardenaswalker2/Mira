package com.veterinaria.clinicaapp.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CitaDTO {
    // Datos de la Cita
    private String id;
    private String motivo;
    private String estado;
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaHoraConfirmada;

    // Datos relacionados (que llenaremos en la capa de servicio)
    private String nombreMascota;
    private String nombreClinica;
    private String nombreUsuario;
}