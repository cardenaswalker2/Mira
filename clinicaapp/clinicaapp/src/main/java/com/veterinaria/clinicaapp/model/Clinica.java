package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Document(collection = "clinicas")
@Data
@NoArgsConstructor
public class Clinica {

    @Id
    private String id;
    private String nombre;
    private String direccion;
    private Double latitud;
    private Double longitud;
    private String telefono;
    private String horarioAtencion;
    private List<String> serviciosOfrecidos; // Guardamos los display names del Enum
}