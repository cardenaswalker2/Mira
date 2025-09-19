package com.veterinaria.clinicaapp.model.enums;

public enum RazaGato {
    SIAMES("Siamés"),
    PERSA("Persa"),
    BENGALI("Bengala (Bengalí)"),
    RAGDOLL("Ragdoll"),
    SPHYNX("Sphynx (Esfinge)"),
    MAINE_COON("Maine Coon"),
    CRIOLLO("Criollo / Mestizo"),
    OTRO("Otro");

    private final String displayName;
    RazaGato(String displayName) { this.displayName = displayName; }
    public String getDisplayName() { return displayName; }
}