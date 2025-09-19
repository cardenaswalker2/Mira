package com.veterinaria.clinicaapp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;

@Document(collection = "servicios")
@Data
@NoArgsConstructor
public class Servicio {

    @Id
    private String id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;

    /**
     * Constructor con todos los campos para facilitar la creación de objetos de servicio.
     * @param nombre El nombre del servicio (ej: "Consulta General").
     * @param descripcion Una breve explicación de lo que incluye el servicio.
     * @param precio El costo del servicio.
     */
    public Servicio(String nombre, String descripcion, BigDecimal precio) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
    }
}