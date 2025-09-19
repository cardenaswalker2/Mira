package com.veterinaria.clinicaapp.controller;

import com.veterinaria.clinicaapp.model.Cita;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.repository.CitaRepository;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import com.veterinaria.clinicaapp.service.IPdfService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/admin") // Todas las rutas de este controlador empiezan con /admin
public class ReportesController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private IPdfService pdfService;

    /**
     * Muestra la página de reportes. Si se proporcionan fechas,
     * busca los datos y los muestra en tablas.
     */
    @GetMapping("/reportes")
    public String paginaDeReportes(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {
        
        // Si el usuario ha enviado un rango de fechas, realizamos la búsqueda
        if (fechaInicio != null && fechaFin != null) {
            List<Cita> citasFiltradas = citaRepository.findAllByFechaSolicitudBetween(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.MAX));
            model.addAttribute("citas", citasFiltradas);

            List<Usuario> usuariosFiltrados = usuarioRepository.findAllByFechaRegistroBetween(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.MAX));
            model.addAttribute("usuarios", usuariosFiltrados);
            
            model.addAttribute("fechaInicio", fechaInicio);
            model.addAttribute("fechaFin", fechaFin);
            model.addAttribute("busquedaRealizada", true);
        } else {
            // Si no se ha buscado nada, pasamos listas vacías
            model.addAttribute("citas", Collections.emptyList());
            model.addAttribute("usuarios", Collections.emptyList());
            model.addAttribute("busquedaRealizada", false);
        }
        
        model.addAttribute("pageTitle", "Reportes por Fecha");
        return "admin/reportes";
    }

    /**
     * Genera y descarga el reporte en formato PDF para el rango de fechas especificado.
     */
    @GetMapping("/reportes/pdf")
    public ResponseEntity<byte[]> descargarReportePdf(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
    
        try {
            // Buscamos los mismos datos que en la página de reportes
            List<Cita> citasFiltradas = citaRepository.findAllByFechaSolicitudBetween(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.MAX));
            List<Usuario> usuariosFiltrados = usuarioRepository.findAllByFechaRegistroBetween(fechaInicio.atStartOfDay(), fechaFin.atTime(LocalTime.MAX));

            // Llamamos al servicio para generar el PDF
            byte[] pdfBytes = pdfService.generarPdfReporte(usuariosFiltrados, citasFiltradas, fechaInicio, fechaFin);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            String filename = "reporte-clinicaapp-" + fechaInicio + "-a-" + fechaFin + ".pdf";
            headers.setContentDispositionFormData("attachment", filename);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");
            
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            // En una aplicación real, aquí registrarías el error en un log
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}