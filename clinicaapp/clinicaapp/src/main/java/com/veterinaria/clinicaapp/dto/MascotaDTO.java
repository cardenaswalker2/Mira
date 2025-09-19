package com.veterinaria.clinicaapp.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class MascotaDTO {
    private String id;
    private String nombre;
    private String especie;
    private String raza;
    private LocalDate fechaNacimiento;
    private String usuarioId;
}