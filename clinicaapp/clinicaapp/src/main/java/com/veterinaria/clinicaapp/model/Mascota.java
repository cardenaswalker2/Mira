package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "mascotas")
@Data
@NoArgsConstructor
public class Mascota {

    @Id
    private String id;
    private String nombre;
    private String especie; // Guardamos el display name del Enum
    private String raza;    // Guardamos el display name del Enum
    private LocalDate fechaNacimiento;
    private String usuarioId; // Enlace al dueño
}