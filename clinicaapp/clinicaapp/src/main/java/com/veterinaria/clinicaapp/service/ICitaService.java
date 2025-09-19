package com.veterinaria.clinicaapp.service;

import com.veterinaria.clinicaapp.dto.CitaDTO;
import java.util.List;

/**
 * Interfaz para el servicio que maneja la lógica de negocio de las Citas.
 * Define los "contratos" de lo que el servicio puede hacer.
 */
public interface ICitaService {

    /**
     * Obtiene una lista de todas las citas para el usuario actualmente autenticado,
     * ya convertidas a un formato DTO listo para ser usado por la vista.
     * 
     * @return Una lista de objetos CitaDTO. La lista estará vacía si el usuario no tiene citas.
     */
    List<CitaDTO> findByUsuarioAutenticado();

    // Aquí podríamos añadir más métodos en el futuro, como:
    // void solicitarNuevaCita(SolicitudCitaDTO solicitudDTO);
    // void cancelarCita(String citaId);
}