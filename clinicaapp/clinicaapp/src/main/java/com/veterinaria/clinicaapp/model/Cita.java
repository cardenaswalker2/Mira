package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Document(collection = "citas")
@Data
@NoArgsConstructor
public class Cita {

    @Id
    private String id;
    private String usuarioId;
    private String mascotaId;
    private String clinicaId;
    private String motivo;
    private String estado; // SOLICITADA, CONFIRMADA, COMPLETADA, CANCELADA
    private LocalDateTime fechaSolicitud;
    private LocalDateTime fechaHoraConfirmada;
}