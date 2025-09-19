package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "resenas")
@Data
@NoArgsConstructor
public class Resena {
    @Id
    private String id;
    private String clinicaId;
    private String usuarioId;
    private String nombreUsuario;
    private int calificacion; // 1 a 5
    private String comentario;
    private LocalDateTime fecha;
}