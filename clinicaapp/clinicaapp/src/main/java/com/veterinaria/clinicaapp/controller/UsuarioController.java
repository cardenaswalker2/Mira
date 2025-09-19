package com.veterinaria.clinicaapp.controller;

// Modelos y DTOs
import com.veterinaria.clinicaapp.dto.CitaDTO;
import com.veterinaria.clinicaapp.dto.VisitaDTO;
import com.veterinaria.clinicaapp.model.Cita;
import com.veterinaria.clinicaapp.model.Clinica;
import com.veterinaria.clinicaapp.model.Mascota;
import com.veterinaria.clinicaapp.model.Recordatorio;
import com.veterinaria.clinicaapp.model.Resena;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.model.Visita;

// Repositorios
import com.veterinaria.clinicaapp.repository.CitaRepository;
import com.veterinaria.clinicaapp.repository.ClinicaRepository;
import com.veterinaria.clinicaapp.repository.MascotaRepository;
import com.veterinaria.clinicaapp.repository.RecordatorioRepository;
import com.veterinaria.clinicaapp.repository.ResenaRepository;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import com.veterinaria.clinicaapp.repository.VisitaRepository;
import com.veterinaria.clinicaapp.service.ICitaService;
// Servicios
import com.veterinaria.clinicaapp.service.IPdfService;
import com.veterinaria.clinicaapp.service.IUsuarioService;

// Spring Framework & Spring Boot
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Java Util & Time
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Optional;

@Controller
@RequestMapping("/usuario")
public class UsuarioController {

    // --- Inyección de SERVICIOS (no repositorios) ---
    @Autowired
    private IUsuarioService usuarioService;

    @Autowired
    private IPdfService pdfService;

    // Inyectamos repositorios que aún son necesarios para lógicas de vista simples
    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private ClinicaRepository clinicaRepository;

    @Autowired
    private ICitaService citaService;

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private VisitaRepository visitaRepository;

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    

    // --- DASHBOARD PRINCIPAL ---
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Usamos el servicio para obtener al usuario autenticado
        Usuario usuarioActual = usuarioService.getUsuarioAutenticado();

        model.addAttribute("usuario", usuarioActual);
        model.addAttribute("pageTitle", "Mi Panel");

        // La lógica de búsqueda de clínicas ahora es pública y está en HomeController
        return "usuario/dashboard_usuario_privado"; // Una vista privada simplificada
    }

    // --- GESTIÓN DE MASCOTAS ---
    @GetMapping("/mascotas")
    public String mostrarPaginaMascotas(Model model) {
        Usuario usuarioActual = usuarioService.getUsuarioAutenticado();

        // La lógica de buscar mascotas podría estar en un 'IMascotaService'
        model.addAttribute("mascotas", mascotaRepository.findByUsuarioId(usuarioActual.getId()));
        model.addAttribute("nuevaMascota", new Mascota());
        model.addAttribute("pageTitle", "Mis Mascotas");

        return "usuario/mis_mascotas";
    }

    @PostMapping("/mascotas/guardar")
    public String guardarMascota(@ModelAttribute("nuevaMascota") Mascota mascota,
            RedirectAttributes redirectAttributes) {
        Usuario usuarioActual = usuarioService.getUsuarioAutenticado();
        mascota.setUsuarioId(usuarioActual.getId());

        // La lógica de guardado debería ir a un 'IMascotaService'
        mascotaRepository.save(mascota);

        redirectAttributes.addFlashAttribute("mensajeExito", "Mascota guardada con éxito.");
        return "redirect:/usuario/mascotas";
    }

    // ... (Aquí irían los métodos para editar, eliminar mascotas, gestionar
    // recordatorios, etc.)
    // La estructura sería la misma: obtener usuario, llamar a un servicio,
    // redirigir.

    // --- HISTORIAL CLÍNICO Y PDF ---
    

    @GetMapping("/visita/{visitaId}/pdf")
    public ResponseEntity<byte[]> descargarHistorialPdf(@PathVariable String visitaId) {
        try {
            // El controlador ya no sabe CÓMO se genera el PDF, solo le pide al servicio que
            // lo haga.
            byte[] pdfBytes = pdfService.generarPdfHistorial(visitaId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "historial.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/visita/{visitaId}/pdf/vista-previa")
    public ResponseEntity<byte[]> previsualizarHistorialPdf(@PathVariable String visitaId) {
        try {
            byte[] pdfBytes = pdfService.generarPdfHistorial(visitaId);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.add("Content-Disposition", "inline; filename=historial.pdf");

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);

        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping("/visita/{visitaId}/ver-pdf")
    public String verPdfEnPagina(@PathVariable String visitaId, Model model) {
        model.addAttribute("visitaId", visitaId);
        model.addAttribute("pageTitle", "Vista Previa del Historial");
        return "usuario/visor_pdf";
    }

    // MÉTODO para mostrar la página "Mis Citas"
    // MÉTODO para mostrar la página "Mis Citas"
    // MÉTODO para mostrar la página "Mis Citas" del usuario
@GetMapping("/citas") // <-- Usamos /citas para que coincida con el enlace del header
public String verMisCitas(Model model) {
    
    // El controlador solo llama al servicio. No sabe cómo funciona por dentro.
    List<CitaDTO> misCitasDTOs = citaService.findByUsuarioAutenticado();
    
    model.addAttribute("misCitas", misCitasDTOs);
    model.addAttribute("pageTitle", "Mis Solicitudes de Cita");
    
    return "usuario/mis_citas";
}

    @GetMapping("/pagos")
    public String mostrarPaginaPagos(Model model) {
        Usuario usuarioActual = usuarioService.getUsuarioAutenticado();

        // 1. Buscamos las mascotas del usuario
        List<Mascota> mascotas = mascotaRepository.findByUsuarioId(usuarioActual.getId());

        // 2. Para cada mascota, buscamos sus visitas
        List<Visita> todasLasVisitas = mascotas.stream()
                .flatMap(mascota -> visitaRepository.findByMascotaIdOrderByFechaVisitaDesc(mascota.getId()).stream())
                .filter(visita -> visita.getEstadoPago() != null) // Filtramos solo las que tienen estado de pago
                .collect(Collectors.toList());

        // 3. Convertimos las Visitas a VisitaDTOs
        List<VisitaDTO> visitasDTO = todasLasVisitas.stream()
                .map(this::convertirVisitaADTO) // Necesitarás un método auxiliar para esto
                .collect(Collectors.toList());

        model.addAttribute("visitasConFactura", visitasDTO);
        model.addAttribute("pageTitle", "Mis Pagos y Facturas");
        return "usuario/mis_pagos";
    }

    // Método auxiliar para convertir Visita a VisitaDTO
    private VisitaDTO convertirVisitaADTO(Visita visita) {
        VisitaDTO dto = new VisitaDTO();
        // ... Llenar el DTO con datos de la visita y la mascota
        Mascota mascota = mascotaRepository.findById(visita.getMascotaId()).orElse(null);
        if (mascota != null)
            dto.setNombreMascota(mascota.getNombre());
        dto.setId(visita.getId());
        dto.setFechaVisita(visita.getFechaVisita());
        dto.setTotalPagado(visita.getTotalPagado());
        dto.setEstadoPago(visita.getEstadoPago());
        return dto;
    }

    @GetMapping("/mascota/{mascotaId}/historial")
public String mostrarHistorialMascota(@PathVariable String mascotaId, Model model, RedirectAttributes redirectAttributes) {
    
    log.info("Intentando acceder al historial de la mascota con ID: {}", mascotaId);

    // PASO 1: Obtener el usuario autenticado de forma segura
    Usuario usuarioActual = usuarioService.getUsuarioAutenticado();
    if (usuarioActual == null) {
        log.error("Error de seguridad: Intento de acceso al historial sin estar autenticado.");
        return "redirect:/login";
    }

    // PASO 2: Buscar la mascota y verificar que exista
    Optional<Mascota> mascotaOpt = mascotaRepository.findById(mascotaId);
    if (mascotaOpt.isEmpty()) {
        log.warn("Intento de acceso a un historial de mascota no existente. ID: {}", mascotaId);
        redirectAttributes.addFlashAttribute("mensajeError", "La mascota que buscas no existe.");
        return "redirect:/usuario/mascotas";
    }
    Mascota mascota = mascotaOpt.get();

    // PASO 3: Verificar que la mascota pertenece al usuario actual (¡CRUCIAL!)
    if (!mascota.getUsuarioId().equals(usuarioActual.getId())) {
        log.warn("Intento de acceso no autorizado al historial. Usuario: {}, Mascota: {}", usuarioActual.getCorreo(), mascotaId);
        redirectAttributes.addFlashAttribute("mensajeError", "No tienes permiso para ver este historial.");
        return "redirect:/usuario/mascotas";
    }

    // PASO 4: Buscar las visitas y pasar los datos a la vista
    List<Visita> visitas = visitaRepository.findByMascotaIdOrderByFechaVisitaDesc(mascotaId);
    
    model.addAttribute("mascota", mascota);
    model.addAttribute("visitas", visitas); // 'visitas' será una lista vacía si no hay, pero nunca null.
    model.addAttribute("pageTitle", "Historial de " + mascota.getNombre());
    
    log.info("Mostrando historial para la mascota '{}' con {} visitas.", mascota.getNombre(), visitas.size());
    return "usuario/historial_mascota";
}


    // MÉTODO para MOSTRAR el formulario de "Editar Perfil"
@GetMapping("/perfil")
public String mostrarFormularioPerfil(Model model) {
    // Usamos el servicio para obtener al usuario actual
    Usuario usuarioActual = usuarioService.getUsuarioAutenticado();
    
    model.addAttribute("usuario", usuarioActual);
    model.addAttribute("pageTitle", "Editar Mi Perfil");
    
    return "usuario/form_perfil";
}

// MÉTODO para GUARDAR los cambios del perfil
@PostMapping("/perfil/guardar")
public String guardarPerfil(@ModelAttribute("usuario") Usuario usuarioForm, RedirectAttributes redirectAttributes) {
    try {
        // El controlador ya no sabe cómo se guarda. Solo le pide al servicio que lo haga.
        usuarioService.actualizarPerfil(usuarioForm);
        
        redirectAttributes.addFlashAttribute("mensajeExito", "¡Tu perfil ha sido actualizado correctamente!");
    } catch (Exception e) {
        redirectAttributes.addFlashAttribute("mensajeError", "Error al actualizar el perfil.");
    }
    
    return "redirect:/usuario/perfil";
}
}