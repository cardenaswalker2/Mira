package com.veterinaria.clinicaapp.model.enums;

public enum Especie {
    PERRO("Perro"),
    GATO("Gato");

    private final String displayName;

    Especie(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}