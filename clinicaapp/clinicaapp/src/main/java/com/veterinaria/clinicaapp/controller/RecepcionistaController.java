package com.veterinaria.clinicaapp.controller;

import com.veterinaria.clinicaapp.dto.CitaDTO; // <-- IMPORTACIÓN CORREGIDA
import com.veterinaria.clinicaapp.model.Cita;
import com.veterinaria.clinicaapp.model.Clinica;
import com.veterinaria.clinicaapp.model.Mascota;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.repository.CitaRepository;
import com.veterinaria.clinicaapp.repository.ClinicaRepository;
import com.veterinaria.clinicaapp.repository.MascotaRepository;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/recepcion")
public class RecepcionistaController {

    @Autowired private CitaRepository citaRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ClinicaRepository clinicaRepository;
    @Autowired private MascotaRepository mascotaRepository;

    @GetMapping("/dashboard")
    public String dashboardRecepcionista(Model model,
                                         @RequestParam(name = "citaPage", defaultValue = "0") int citaPage,
                                         @RequestParam(name = "citaSize", defaultValue = "10") int citaSize,
                                         @RequestParam(name = "citaSort", defaultValue = "fechaSolicitud,desc") String[] citaSort) {
        
        model.addAttribute("pageTitle", "Panel de Recepción");

        try {
            // --- LÍNEAS CORREGIDAS ---
            String citaSortField = citaSort[0];
            String citaSortDir = citaSort.length > 1 ? citaSort[1] : "desc";
            
            Sort.Order citaOrder = new Sort.Order(citaSortDir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, citaSortField);
            Pageable citaPageable = PageRequest.of(citaPage, citaSize, Sort.by(citaOrder));
            
            Page<Cita> paginaCitas = citaRepository.findAll(citaPageable);
            
            // Convertimos la página de Cita a una página de CitaDTO
            Page<CitaDTO> paginaCitasView = paginaCitas.map(cita -> {
                Usuario usuario = usuarioRepository.findById(cita.getUsuarioId()).orElse(null);
                Clinica clinica = clinicaRepository.findById(cita.getClinicaId()).orElse(null);
                Mascota mascota = mascotaRepository.findById(cita.getMascotaId()).orElse(null);
                
                // --- Usamos CitaDTO ---
                CitaDTO dto = new CitaDTO();
                dto.setId(cita.getId());
                dto.setMotivo(cita.getMotivo());
                dto.setEstado(cita.getEstado());
                dto.setFechaSolicitud(cita.getFechaSolicitud());
                dto.setFechaHoraConfirmada(cita.getFechaHoraConfirmada());
                if (mascota != null) dto.setNombreMascota(mascota.getNombre());
                if (clinica != null) dto.setNombreClinica(clinica.getNombre());
                if (usuario != null) dto.setNombreUsuario(usuario.getNombre());
                
                return dto;
            });
            
            model.addAttribute("paginaCitas", paginaCitasView);
            model.addAttribute("citaSortField", citaSortField);
            model.addAttribute("citaSortDir", citaSortDir);
            model.addAttribute("reverseCitaSortDir", citaSortDir.equals("asc") ? "desc" : "asc");

        } catch (Exception e) {
            model.addAttribute("paginaCitas", Page.empty());
        }
        
        return "recepcion/dashboard_recepcionista";
    }
}