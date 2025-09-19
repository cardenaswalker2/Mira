package com.veterinaria.clinicaapp.controller;

import com.veterinaria.clinicaapp.model.Clinica;
import com.veterinaria.clinicaapp.model.Resena;
import com.veterinaria.clinicaapp.repository.ClinicaRepository;
import com.veterinaria.clinicaapp.repository.ResenaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ClinicaRepository clinicaRepository;

    @Autowired
    private ResenaRepository resenaRepository;

    // Muestra la página de inicio (landing page)
    @GetMapping({"/", "/index"})
    public String index(Model model) {
        model.addAttribute("pageTitle", "ClínicaApp - Cuidado Veterinario de Confianza");
        return "index";
    }

    // Muestra la página pública de búsqueda de clínicas
    @GetMapping("/buscar")
    public String paginaDeBusqueda(Model model,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   @RequestParam(defaultValue = "nombre,asc") String[] sort) {

        String sortField = sort[0];
        String sortDirection = sort.length > 1 ? sort[1] : "asc";
        Sort sortObj = Sort.by(sortDirection.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortField);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        
        Page<Clinica> paginaClinicas;
        if (keyword != null && !keyword.trim().isEmpty()) {
            paginaClinicas = clinicaRepository.findByNombreContainingIgnoreCase(keyword, pageable);
        } else {
            paginaClinicas = clinicaRepository.findAll(pageable);
        }
        
        model.addAttribute("paginaClinicas", paginaClinicas);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDir", sortDirection);
        model.addAttribute("reverseSortDir", sortDirection.equals("asc") ? "desc" : "asc");
        model.addAttribute("keyword", keyword);
        model.addAttribute("pageTitle", "Buscar Clínicas");
        
        return "buscar_clinicas";
    }

    // Muestra el perfil público de una clínica
    @GetMapping("/clinica/detalle/{id}")
    public String verDetallesClinica(@PathVariable String id, Model model) {
        Clinica clinica = clinicaRepository.findById(id).orElseThrow(() -> new RuntimeException("Clínica no encontrada"));
        List<Resena> resenas = resenaRepository.findByClinicaId(id);
        
        double calificacionPromedio = resenas.stream()
                .mapToInt(Resena::getCalificacion)
                .average()
                .orElse(0.0);
                
        model.addAttribute("clinica", clinica);
        model.addAttribute("resenas", resenas);
        model.addAttribute("calificacionPromedio", calificacionPromedio);
        model.addAttribute("pageTitle", "Detalles de " + clinica.getNombre());
        return "detalle_clinica";
    }

    // Muestra la página de la Oficina Virtual
    @GetMapping("/oficina-virtual")
    public String mostrarOficinaVirtual(Model model) {
        model.addAttribute("pageTitle", "Oficina Virtual de Triaje");
        return "oficina_virtual";
    }
}