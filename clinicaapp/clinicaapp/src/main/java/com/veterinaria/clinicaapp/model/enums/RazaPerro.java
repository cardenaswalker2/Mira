package com.veterinaria.clinicaapp.model.enums;

public enum RazaPerro {
    LABRADOR("Labrador Retriever"),
    BULLDOG("Bulldog Francés"),
    PASTOR_ALEMAN("Pastor Alemán"),
    GOLDEN_RETRIEVER("Golden Retriever"),
    POODLE("Poodle (Caniche)"),
    BEAGLE("Beagle"),
    CRIOLLO("Criollo / Mestizo"),
    OTRO("Otro");
    
    private final String displayName;
    RazaPerro(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}