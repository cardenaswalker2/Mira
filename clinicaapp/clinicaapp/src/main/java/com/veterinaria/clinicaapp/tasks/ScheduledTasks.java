package com.veterinaria.clinicaapp.tasks;

import com.veterinaria.clinicaapp.model.Mascota;
import com.veterinaria.clinicaapp.model.Recordatorio;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.repository.MascotaRepository;
import com.veterinaria.clinicaapp.repository.RecordatorioRepository;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import com.veterinaria.clinicaapp.service.IEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class ScheduledTasks {

    @Autowired
    private RecordatorioRepository recordatorioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private MascotaRepository mascotaRepository;

    @Autowired
    private IEmailService emailService;

    // Se ejecuta todos los días a las 8:00 AM (0 segundos, 0 minutos, 8 en la hora)
    @Scheduled(cron = "0 0 8 * * ?")
    public void enviarRecordatorios() {
        System.out.println(">>> EJECUTANDO TAREA PROGRAMADA: Buscando recordatorios para enviar...");
        
        LocalDate hoy = LocalDate.now();
        LocalDate enUnaSemana = hoy.plusDays(7);

        // Buscamos recordatorios que vencen en los próximos 7 días y que no han sido notificados
        List<Recordatorio> recordatoriosAEnviar = recordatorioRepository.findByFechaProximoRecordatorioBetweenAndRecordatorioEnviadoIsFalse(hoy, enUnaSemana);
        
        if (recordatoriosAEnviar.isEmpty()) {
            System.out.println(">>> No se encontraron nuevos recordatorios para enviar.");
            return;
        }

        System.out.println(">>> Encontrados " + recordatoriosAEnviar.size() + " recordatorios para enviar.");

        for (Recordatorio r : recordatoriosAEnviar) {
            try {
                // Buscamos al dueño y a la mascota para personalizar el correo
                Usuario propietario = usuarioRepository.findById(r.getUsuarioId()).orElse(null);
                Mascota mascota = mascotaRepository.findById(r.getMascotaId()).orElse(null);
                
                if (propietario != null && mascota != null) {
                    String asunto = "⏰ Recordatorio Importante para " + mascota.getNombre() + " - ClínicaApp";
                    
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy");
                    String fechaFormateada = r.getFechaProximoRecordatorio().format(formatter);

                    String cuerpo = String.format(
                        "<html><body>" +
                        "<h3>Hola %s,</h3>" +
                        "<p>Este es un recordatorio amistoso de parte de ClínicaApp.</p>" +
                        "<p>Se acerca la fecha para el siguiente cuidado de tu mascota <strong>%s</strong>:</p>" +
                        "<div style='border-left: 3px solid #5E72E4; padding-left: 15px; margin: 15px 0;'>" +
                        "<strong>Tipo:</strong> %s<br>" +
                        "<strong>Producto/Motivo:</strong> %s<br>" +
                        "<strong>Fecha Recomendada:</strong> %s" +
                        "</div>" +
                        "<p>¡No lo olvides! El cuidado preventivo es la mejor forma de mantener a tu compañero sano y feliz.</p>" +
                        "<p>Saludos,<br>El equipo de ClínicaApp</p>" +
                        "</body></html>",
                        propietario.getNombre(),
                        mascota.getNombre(),
                        r.getTipo(),
                        r.getNombreProducto(),
                        fechaFormateada
                    );
                    
                    emailService.enviarCorreoSimple(propietario.getCorreo(), asunto, cuerpo);
                    
                    // Marcamos el recordatorio como enviado para no notificarlo de nuevo
                    r.setRecordatorioEnviado(true);
                    recordatorioRepository.save(r);
                    
                    System.out.println("Recordatorio enviado a " + propietario.getCorreo() + " para la mascota " + mascota.getNombre());
                }
            } catch (Exception e) {
                System.err.println("Error al procesar el recordatorio con ID " + r.getId() + ": " + e.getMessage());
            }
        }
        System.out.println(">>> TAREA PROGRAMADA FINALIZADA.");
    }
}