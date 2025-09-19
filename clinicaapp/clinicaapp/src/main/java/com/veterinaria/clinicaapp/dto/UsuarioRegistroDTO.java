package com.veterinaria.clinicaapp.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UsuarioRegistroDTO {
    
    private String nombre;
    private String correo;
    private String contrasena;
    private String telefono;
    private Double latitud;
    private Double longitud;

    public UsuarioRegistroDTO(String nombre, String correo, String contrasena, String telefono, Double latitud, Double longitud) {
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
        this.telefono = telefono;
        this.latitud = latitud;
        this.longitud = longitud;
    }
}