package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDate;

@Document(collection = "recordatorios")
@Data
@NoArgsConstructor
public class Recordatorio {
    @Id
    private String id;
    private String mascotaId;
    private String usuarioId;
    private String tipo;
    private String nombreProducto;
    private LocalDate fechaAplicacion;
    private LocalDate fechaProximoRecordatorio;
    private boolean recordatorioEnviado = false;
}