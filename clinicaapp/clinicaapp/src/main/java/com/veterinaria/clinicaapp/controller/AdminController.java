package com.veterinaria.clinicaapp.controller;

// Modelos y DTOs
import com.veterinaria.clinicaapp.dto.CitaDTO;
import com.veterinaria.clinicaapp.model.Cita;
import com.veterinaria.clinicaapp.model.Clinica;
import com.veterinaria.clinicaapp.model.Mascota;
import com.veterinaria.clinicaapp.model.Servicio;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.model.Visita;

// Repositorios (Idealmente se reemplazarían por Servicios)
import com.veterinaria.clinicaapp.repository.CitaRepository;
import com.veterinaria.clinicaapp.repository.ClinicaRepository;
import com.veterinaria.clinicaapp.repository.MascotaRepository;
import com.veterinaria.clinicaapp.repository.ServicioRepository;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import com.veterinaria.clinicaapp.repository.VisitaRepository;

// Servicios
import com.veterinaria.clinicaapp.service.IEmailService;
import com.veterinaria.clinicaapp.service.IPdfService;
import com.veterinaria.clinicaapp.service.ISmsService;

// Spring Framework & Spring Boot
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Java Util & Time
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    // --- INYECCIÓN DE DEPENDENCIAS ---
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private ClinicaRepository clinicaRepository;
    @Autowired private CitaRepository citaRepository;
    @Autowired private MascotaRepository mascotaRepository;
    @Autowired private VisitaRepository visitaRepository;
    @Autowired private ServicioRepository servicioRepository;
    @Autowired private IEmailService emailService;
    @Autowired private IPdfService pdfService;
    @Autowired private ISmsService smsService;

    // --- DASHBOARD DE ADMIN ---
    @GetMapping("/dashboard")
    public String adminDashboard(Model model, @RequestParam(name = "citaPage", defaultValue = "0") int citaPage) {
        model.addAttribute("pageTitle", "Panel de Administración");
        
        // Estadísticas del día
        LocalDateTime inicioDelDia = LocalDate.now().atStartOfDay();
        LocalDateTime finDelDia = LocalDate.now().atTime(LocalTime.MAX);
        model.addAttribute("citasSolicitadasHoy", citaRepository.countByFechaSolicitudBetween(inicioDelDia, finDelDia));
        model.addAttribute("nuevosUsuariosHoy", usuarioRepository.countByFechaRegistroBetween(inicioDelDia, finDelDia));

        // Paginación de Citas
        Pageable pageable = PageRequest.of(citaPage, 10, Sort.by("fechaSolicitud").descending());
        Page<Cita> paginaCitas = citaRepository.findAll(pageable);
        Page<CitaDTO> paginaCitasView = paginaCitas.map(this::convertirCitaADTO); // Convertimos a DTO
        
        model.addAttribute("paginaCitas", paginaCitasView);
        return "admin/dashboard_admin";
    }

    // --- GESTIÓN DE CITAS ---
    @GetMapping("/citas/confirmar/{id}")
    public String mostrarFormularioConfirmacion(@PathVariable String id, Model model) {
        Cita cita = citaRepository.findById(id).orElseThrow();
        Mascota mascota = mascotaRepository.findById(cita.getMascotaId()).orElse(null);
        Usuario propietario = (mascota != null) ? usuarioRepository.findById(mascota.getUsuarioId()).orElse(null) : null;
        
        model.addAttribute("cita", cita);
        model.addAttribute("propietario", propietario);
        model.addAttribute("mascota", mascota);
        model.addAttribute("pageTitle", "Confirmar Cita");
        return "admin/form_confirmar_cita";
    }

    @PostMapping("/citas/confirmar/guardar")
    public String guardarConfirmacionCita(@ModelAttribute Cita citaForm, @RequestParam String correoDestino, RedirectAttributes redirectAttributes) {
        Cita citaDB = citaRepository.findById(citaForm.getId()).orElseThrow();
        citaDB.setEstado("CONFIRMADA");
        citaDB.setFechaHoraConfirmada(citaForm.getFechaHoraConfirmada());
        citaRepository.save(citaDB);
        
        try {
            // Enviar notificaciones
            emailService.enviarCorreoSimple(correoDestino, "Cita Confirmada", "El cuerpo de tu correo...");
            // smsService.enviarSms(...)
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Cita confirmada, pero falló el envío de notificaciones.");
            return "redirect:/admin/dashboard";
        }
        
        redirectAttributes.addFlashAttribute("mensajeExito", "Cita confirmada y notificación enviada.");
        return "redirect:/admin/dashboard";
    }
    
    // --- GESTIÓN DE VISITAS (HISTORIAL) ---
    @GetMapping("/visita/registrar/{citaId}")
    public String mostrarFormularioVisita(@PathVariable String citaId, Model model) {
        Cita cita = citaRepository.findById(citaId).orElseThrow();
        Visita nuevaVisita = new Visita();
        nuevaVisita.setCitaId(cita.getId());
        nuevaVisita.setMascotaId(cita.getMascotaId());
        nuevaVisita.setClinicaId(cita.getClinicaId());
        
        model.addAttribute("visita", nuevaVisita);
        model.addAttribute("catalogoServicios", servicioRepository.findAll());
        model.addAttribute("pageTitle", "Registrar Visita Clínica");
        return "admin/form_registrar_visita";
    }

    @PostMapping("/visita/guardar")
    public String guardarVisita(@ModelAttribute Visita visita, RedirectAttributes redirectAttributes) {
        visita.setFechaVisita(LocalDate.now());
        BigDecimal totalCalculado = BigDecimal.ZERO;
        if (visita.getItems() != null) {
            for (Visita.ItemFactura item : visita.getItems()) {
                BigDecimal subtotal = item.getPrecioUnitario().multiply(new BigDecimal(item.getCantidad()));
                item.setSubtotal(subtotal);
                totalCalculado = totalCalculado.add(subtotal);
            }
        }
        visita.setTotalPagado(totalCalculado);
        visita.setEstadoPago("PENDIENTE");
        visitaRepository.save(visita);

        Cita citaOriginal = citaRepository.findById(visita.getCitaId()).orElse(null);
        if (citaOriginal != null) {
            citaOriginal.setEstado("COMPLETADA");
            citaRepository.save(citaOriginal);
        }
        
        redirectAttributes.addFlashAttribute("mensajeExito", "Historial y factura guardados.");
        return "redirect:/admin/dashboard";
    }

    // --- MÉTODO AUXILIAR PARA CONVERTIR CITA A DTO ---
    private CitaDTO convertirCitaADTO(Cita cita) {
        Usuario usuario = usuarioRepository.findById(cita.getUsuarioId()).orElse(null);
        Clinica clinica = clinicaRepository.findById(cita.getClinicaId()).orElse(null);
        Mascota mascota = mascotaRepository.findById(cita.getMascotaId()).orElse(null);
        
        CitaDTO dto = new CitaDTO();
        dto.setId(cita.getId());
        dto.setEstado(cita.getEstado());
        dto.setFechaSolicitud(cita.getFechaSolicitud());
        dto.setFechaHoraConfirmada(cita.getFechaHoraConfirmada());
        if(mascota != null) dto.setNombreMascota(mascota.getNombre());
        if(clinica != null) dto.setNombreClinica(clinica.getNombre());
        if(usuario != null) dto.setNombreUsuario(usuario.getNombre());
        
        return dto;
    }


    // --- GESTIÓN DE USUARIOS ---

    @GetMapping("/usuarios")
    public String gestionarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioRepository.findAll());
        model.addAttribute("pageTitle", "Gestión de Usuarios");
        return "admin/gestion_usuarios";
    }

    @PostMapping("/usuarios/cambiar-rol/{id}")
    public String cambiarRolUsuario(@PathVariable String id, @RequestParam String rol, RedirectAttributes redirectAttributes) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        // Asumimos que el rol viene como "USER", "ADMIN", etc. desde el formulario
        usuario.setRol(com.veterinaria.clinicaapp.model.enums.Role.valueOf("ROLE_" + rol.toUpperCase()));
        usuarioRepository.save(usuario);
        redirectAttributes.addFlashAttribute("mensajeExito", "Rol actualizado para " + usuario.getCorreo());
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/cambiar-estado/{id}")
    public String cambiarEstadoUsuario(@PathVariable String id, RedirectAttributes redirectAttributes) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String correoAdminActual = auth.getName();
        Usuario adminActual = usuarioRepository.findByCorreo(correoAdminActual).orElseThrow();

        // Evita que el admin se desactive a sí mismo
        if (adminActual.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("mensajeError", "Acción no permitida: No puedes desactivar tu propia cuenta.");
            return "redirect:/admin/usuarios";
        }

        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        usuario.setActivo(!usuario.isEnabled()); // Invierte el estado actual
        usuarioRepository.save(usuario);
        redirectAttributes.addFlashAttribute("mensajeExito", "Estado actualizado para " + usuario.getCorreo());
        return "redirect:/admin/usuarios";
    }

    // --- GESTIÓN DE CLÍNICAS ---
    
    @GetMapping("/gestion-clinicas")
    public String gestionarClinicas(Model model, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nombre").ascending());
        Page<Clinica> paginaClinicas = clinicaRepository.findAll(pageable);
        model.addAttribute("paginaClinicas", paginaClinicas);
        model.addAttribute("pageTitle", "Gestión de Clínicas");
        return "admin/gestion_clinicas";
    }

    @GetMapping("/clinicas/nueva")
    public String formularioNuevaClinica(Model model) {
        model.addAttribute("clinica", new Clinica());
        model.addAttribute("pageTitle", "Nueva Clínica");
        return "admin/form_clinica";
    }

    @GetMapping("/clinicas/editar/{id}")
    public String formularioEditarClinica(@PathVariable String id, Model model) {
        Clinica clinica = clinicaRepository.findById(id).orElseThrow();
        model.addAttribute("clinica", clinica);
        model.addAttribute("pageTitle", "Editando Clínica");
        return "admin/form_clinica";
    }

    @PostMapping("/clinicas/guardar")
    public String guardarClinica(@ModelAttribute Clinica clinica, RedirectAttributes redirectAttributes) {
        clinicaRepository.save(clinica);
        redirectAttributes.addFlashAttribute("mensajeExito", "Clínica guardada con éxito.");
        return "redirect:/admin/gestion-clinicas";
    }

    @PostMapping("/clinicas/eliminar/{id}")
public String eliminarClinica(@PathVariable String id, RedirectAttributes redirectAttributes) {
    
    // Creamos una lista de los estados que consideramos "inactivos"
    List<String> estadosInactivos = List.of("COMPLETADA", "CANCELADA");
    
    // Usamos el nuevo método del repositorio para comprobar si hay citas activas
    if (citaRepository.existsByClinicaIdAndEstadoNotIn(id, estadosInactivos)) {
         redirectAttributes.addFlashAttribute("mensajeError", "No se puede eliminar la clínica porque tiene citas activas (solicitadas o confirmadas) asociadas.");
         return "redirect:/admin/gestion-clinicas";
    }
    
    // Si no hay citas activas, procedemos a eliminar la clínica
    clinicaRepository.deleteById(id);
    redirectAttributes.addFlashAttribute("mensajeExito", "Clínica eliminada correctamente.");
    return "redirect:/admin/gestion-clinicas";
}

    // --- GESTIÓN DE SERVICIOS ---

    @GetMapping("/servicios")
    public String gestionarServicios(Model model) {
        model.addAttribute("servicios", servicioRepository.findAll());
        model.addAttribute("nuevoServicio", new Servicio());
        model.addAttribute("pageTitle", "Gestionar Servicios y Precios");
        return "admin/gestion_servicios";
    }

    @GetMapping("/servicios/editar/{id}")
    public String formularioEditarServicio(@PathVariable String id, Model model) {
        Servicio servicio = servicioRepository.findById(id).orElseThrow();
        model.addAttribute("nuevoServicio", servicio); // Reutilizamos el mismo objeto de formulario
        model.addAttribute("servicios", servicioRepository.findAll()); // Pasamos la lista para la tabla
        model.addAttribute("pageTitle", "Editando Servicio");
        return "admin/gestion_servicios";
    }

    @PostMapping("/servicios/guardar")
    public String guardarServicio(@ModelAttribute("nuevoServicio") Servicio servicio, RedirectAttributes redirectAttributes) {
        servicioRepository.save(servicio);
        redirectAttributes.addFlashAttribute("mensajeExito", "Servicio guardado exitosamente.");
        return "redirect:/admin/servicios";
    }

    @PostMapping("/servicios/eliminar/{id}")
    public String eliminarServicio(@PathVariable String id, RedirectAttributes redirectAttributes) {
        // Aquí podrías añadir lógica para comprobar si el servicio está en uso en alguna factura
        servicioRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("mensajeExito", "Servicio eliminado correctamente.");
        return "redirect:/admin/servicios";
    }
    
    // ... Aquí irían los demás métodos de gestión (usuarios, clínicas, servicios, reportes)
}