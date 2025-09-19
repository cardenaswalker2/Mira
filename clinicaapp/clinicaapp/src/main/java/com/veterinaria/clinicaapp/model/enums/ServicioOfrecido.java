package com.veterinaria.clinicaapp.model.enums;

public enum ServicioOfrecido {
    CONSULTA_GENERAL("Consulta General"),
    URGENCIAS_24H("Urgencias 24h"),
    CIRUGIA("Cirugía"),
    VACUNACION("Vacunación"),
    ODONTOLOGIA("Odontología"),
    PELUQUERIA("Peluquería y Estética"),
    FARMACIA("Farmacia"),
    LABORATORIO("Laboratorio");

    private final String displayName;
    ServicioOfrecido(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}