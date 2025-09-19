package com.veterinaria.clinicaapp.service;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.veterinaria.clinicaapp.model.*;
import com.veterinaria.clinicaapp.repository.*; // <-- Importante
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

@Service
public class PdfServiceImpl implements IPdfService {

    @Autowired
    private TemplateEngine templateEngine;

    // Inyectamos todos los repositorios que necesitamos para buscar los datos
    @Autowired private VisitaRepository visitaRepository;
    @Autowired private MascotaRepository mascotaRepository;
    @Autowired private ClinicaRepository clinicaRepository;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private CitaRepository citaRepository;

    // Método privado reutilizable (sin cambios)
    private byte[] generarPdfDesdeHtml(String templateName, Context context) {
        String htmlProcesado = templateEngine.process(templateName, context);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        HtmlConverter.convertToPdf(htmlProcesado, outputStream, new ConverterProperties());
        return outputStream.toByteArray();
    }

    @Override
    public byte[] generarPdfHistorial(String visitaId) {
        Visita visita = visitaRepository.findById(visitaId).orElseThrow();
        Mascota mascota = mascotaRepository.findById(visita.getMascotaId()).orElseThrow();
        Clinica clinica = clinicaRepository.findById(visita.getClinicaId()).orElseThrow();
        Usuario propietario = usuarioRepository.findById(mascota.getUsuarioId()).orElseThrow();
        
        Context context = new Context();
        context.setVariable("visita", visita);
        context.setVariable("mascota", mascota);
        context.setVariable("clinica", clinica);
        context.setVariable("propietario", propietario);
        return generarPdfDesdeHtml("pdf/historial_template", context);
    }

    @Override
    public byte[] generarPdfFactura(String visitaId) {
        Visita visita = visitaRepository.findById(visitaId).orElseThrow();
        Mascota mascota = mascotaRepository.findById(visita.getMascotaId()).orElseThrow();
        Clinica clinica = clinicaRepository.findById(visita.getClinicaId()).orElseThrow();
        Usuario propietario = usuarioRepository.findById(mascota.getUsuarioId()).orElseThrow();

        Context context = new Context();
        context.setVariable("visita", visita);
        context.setVariable("mascota", mascota);
        context.setVariable("clinica", clinica);
        context.setVariable("propietario", propietario);
        return generarPdfDesdeHtml("pdf/factura_template", context);
    }

    @Override
    public byte[] generarPdfCita(String citaId) {
        Cita cita = citaRepository.findById(citaId).orElseThrow();
        Mascota mascota = mascotaRepository.findById(cita.getMascotaId()).orElseThrow();
        Clinica clinica = clinicaRepository.findById(cita.getClinicaId()).orElseThrow();
        Usuario propietario = usuarioRepository.findById(mascota.getUsuarioId()).orElseThrow();

        Context context = new Context();
        context.setVariable("cita", cita);
        context.setVariable("mascota", mascota);
        context.setVariable("clinica", clinica);
        context.setVariable("propietario", propietario);
        return generarPdfDesdeHtml("pdf/cita_template", context);
    }

    @Override
    public byte[] generarPdfReporte(List<Usuario> usuarios, List<Cita> citas, LocalDate fechaInicio, LocalDate fechaFin) {
        Context context = new Context();
        context.setVariable("usuarios", usuarios);
        context.setVariable("citas", citas);
        context.setVariable("fechaInicio", fechaInicio);
        context.setVariable("fechaFin", fechaFin);
        return generarPdfDesdeHtml("pdf/reporte_template", context);
    }
}