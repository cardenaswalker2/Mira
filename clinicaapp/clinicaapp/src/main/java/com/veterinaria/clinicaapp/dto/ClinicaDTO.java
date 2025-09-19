package com.veterinaria.clinicaapp.dto;

import lombok.Data;
import java.util.List;

@Data
public class ClinicaDTO {
    private String id;
    private String nombre;
    private String direccion;
    private Double latitud;
    private Double longitud;
    private String telefono;
    private String horarioAtencion;
    private List<String> serviciosOfrecidos;
}