package com.veterinaria.clinicaapp.service;

import com.veterinaria.clinicaapp.dto.CitaDTO;
import com.veterinaria.clinicaapp.model.Cita;
import com.veterinaria.clinicaapp.model.Clinica;
import com.veterinaria.clinicaapp.model.Mascota;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.repository.CitaRepository;
import com.veterinaria.clinicaapp.repository.ClinicaRepository;
import com.veterinaria.clinicaapp.repository.MascotaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CitaServiceImpl implements ICitaService {

    @Autowired
    private IUsuarioService usuarioService;
    
    @Autowired
    private CitaRepository citaRepository;
    
    @Autowired
    private MascotaRepository mascotaRepository;
    
    @Autowired
    private ClinicaRepository clinicaRepository;

    /**
     * Busca todas las citas del usuario que ha iniciado sesión
     * y las convierte en una lista de DTOs para ser usadas en la vista.
     */
    @Override
    public List<CitaDTO> findByUsuarioAutenticado() {
        Usuario usuarioActual = usuarioService.getUsuarioAutenticado();
        if (usuarioActual == null) {
            return List.of(); // Devuelve una lista vacía si no hay usuario autenticado
        }
        
        List<Cita> misCitas = citaRepository.findByUsuarioId(usuarioActual.getId());
        
        return misCitas.stream()
            .map(this::convertirCitaADTO)
            .collect(Collectors.toList());
    }

    /**
     * Método auxiliar privado para convertir un objeto Cita a un CitaDTO.
     * Centraliza la lógica de conversión en un solo lugar.
     * @param cita El objeto Cita a convertir.
     * @return El CitaDTO resultante.
     */
    private CitaDTO convertirCitaADTO(Cita cita) {
        // Buscamos los datos relacionados en sus respectivos repositorios
        Mascota mascota = mascotaRepository.findById(cita.getMascotaId()).orElse(null);
        Clinica clinica = clinicaRepository.findById(cita.getClinicaId()).orElse(null);
        
        CitaDTO dto = new CitaDTO();
        dto.setId(cita.getId());
        dto.setMotivo(cita.getMotivo());
        dto.setEstado(cita.getEstado());
        dto.setFechaSolicitud(cita.getFechaSolicitud());
        dto.setFechaHoraConfirmada(cita.getFechaHoraConfirmada());
        
        // Asignamos los nombres de los objetos relacionados (con valores por defecto por si se borraron)
        dto.setNombreMascota(mascota != null ? mascota.getNombre() : "Mascota Eliminada");
        dto.setNombreClinica(clinica != null ? clinica.getNombre() : "Clínica Eliminada");
        
        // El nombre de usuario también lo añadimos por si es útil para el admin DTO en el futuro
        Usuario usuario = usuarioService.getUsuarioAutenticado(); // O buscarlo por cita.getUsuarioId() si es para admin
        if(usuario != null) {
             dto.setNombreUsuario(usuario.getNombre());
        }
        
        return dto;
    }
}