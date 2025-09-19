package com.veterinaria.clinicaapp.service;

import com.veterinaria.clinicaapp.model.Cita;
import com.veterinaria.clinicaapp.model.Usuario;

import java.time.LocalDate;
import java.util.List;

/**
 * Interfaz para el servicio de generación de documentos PDF.
 * Define los "contratos" de lo que el servicio puede hacer, sin preocuparse
 * de CÓMO lo hace. Esto permite desacoplar la lógica de negocio.
 */
public interface IPdfService {

    /**
     * Genera el PDF de un historial clínico a partir del ID de una visita.
     * @param visitaId El ID del documento de la Visita.
     * @return Un array de bytes que representa el archivo PDF.
     * @throws Exception si ocurre un error al buscar los datos o generar el PDF.
     */
    byte[] generarPdfHistorial(String visitaId) throws Exception;

    /**
     * Genera el PDF de una factura a partir del ID de una visita.
     * @param visitaId El ID del documento de la Visita.
     * @return Un array de bytes que representa el archivo PDF.
     */
    byte[] generarPdfFactura(String visitaId); // Simplificado para seguir el mismo patrón

    /**
     * Genera el PDF con el resumen de una cita confirmada.
     * @param citaId El ID del documento de la Cita.
     * @return Un array de bytes que representa el archivo PDF.
     */
    byte[] generarPdfCita(String citaId); // Simplificado

    /**
     * Genera un PDF con el reporte de actividad en un rango de fechas.
     * @param usuarios La lista de nuevos usuarios.
     * @param citas La lista de nuevas citas.
     * @param fechaInicio La fecha de inicio del reporte.
     * @param fechaFin La fecha de fin del reporte.
     * @return Un array de bytes que representa el archivo PDF.
     */
    byte[] generarPdfReporte(List<Usuario> usuarios, List<Cita> citas, LocalDate fechaInicio, LocalDate fechaFin);
}