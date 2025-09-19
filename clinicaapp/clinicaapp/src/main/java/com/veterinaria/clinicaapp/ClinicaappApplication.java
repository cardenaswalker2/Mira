package com.veterinaria.clinicaapp;

import com.github.javafaker.Faker;
import com.veterinaria.clinicaapp.model.*;
import com.veterinaria.clinicaapp.model.enums.Role;
import com.veterinaria.clinicaapp.model.enums.ServicioOfrecido;
import com.veterinaria.clinicaapp.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

@SpringBootApplication
@EnableScheduling
public class ClinicaappApplication {

    public static void main(String[] args) {
        SpringApplication.run(ClinicaappApplication.class, args);
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // Script para poblar la base de datos con un ecosistema completo en el primer arranque
    @Bean
    CommandLineRunner initDatabase(
        UsuarioRepository usuarioRepository, 
        ClinicaRepository clinicaRepository,
        MascotaRepository mascotaRepository,
        CitaRepository citaRepository,
        VisitaRepository visitaRepository,
        ServicioRepository servicioRepository,
        PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                System.out.println(">>> Inicializando base de datos con datos de prueba...");
                
                Faker faker = new Faker(Locale.forLanguageTag("es"));
                Random random = new Random();

                // 1. CREAR USUARIOS CON ROLES Y CONTRASEÑAS ENCRIPTADAS
                Usuario admin = new Usuario();
                admin.setNombre("Admin General");
                admin.setCorreo("admin@clinica.app");
                admin.setContrasena(passwordEncoder.encode("123"));
                admin.setRol(Role.ROLE_ADMIN);
                admin.setFechaRegistro(LocalDateTime.now());
                usuarioRepository.save(admin);

                Usuario user = new Usuario();
                user.setNombre("Carlos Vives");
                user.setCorreo("user@clinica.app");
                user.setContrasena(passwordEncoder.encode("123"));
                user.setRol(Role.ROLE_USER);
                user.setTelefono("+573001234567");
                user.setLatitud(10.4237);
                user.setLongitud(-75.5230);
                user.setFechaRegistro(LocalDateTime.now());
                usuarioRepository.save(user);
                
                Usuario recepcionista = new Usuario();
                recepcionista.setNombre("Laura Recepción");
                recepcionista.setCorreo("recepcion@clinica.app");
                recepcionista.setContrasena(passwordEncoder.encode("123"));
                recepcionista.setRol(Role.ROLE_RECEPCIONISTA);
                recepcionista.setFechaRegistro(LocalDateTime.now());
                usuarioRepository.save(recepcionista);

                // 2. CREAR MASCOTAS PARA EL USUARIO DE PRUEBA
                Mascota mascota1 = new Mascota();
                mascota1.setNombre("Doki");
                mascota1.setEspecie("Perro");
                mascota1.setRaza("Criollo");
                mascota1.setFechaNacimiento(LocalDate.of(2020, 5, 10));
                mascota1.setUsuarioId(user.getId());
                mascotaRepository.save(mascota1);

                Mascota mascota2 = new Mascota();
                mascota2.setNombre("Mishi");
                mascota2.setEspecie("Gato");
                mascota2.setRaza("Siamés");
                mascota2.setFechaNacimiento(LocalDate.of(2022, 1, 15));
                mascota2.setUsuarioId(user.getId());
                mascotaRepository.save(mascota2);

                // 3. CREAR CATÁLOGO DE SERVICIOS
                Servicio s1 = new Servicio("Consulta General", "Chequeo completo de salud.", new BigDecimal("50.00"));
                Servicio s2 = new Servicio("Vacuna Antirrábica", "Dosis anual de refuerzo contra la rabia.", new BigDecimal("30.00"));
                Servicio s3 = new Servicio("Peluquería Completa", "Baño, corte de pelo y limpieza de oídos.", new BigDecimal("45.00"));
                servicioRepository.saveAll(List.of(s1, s2, s3));

                // 4. CREAR CLÍNICAS CON SERVICIOS ALEATORIOS
                List<Clinica> clinicasCreadas = new ArrayList<>();
                List<String> todosLosServicios = new ArrayList<>(Arrays.stream(ServicioOfrecido.values()).map(ServicioOfrecido::getDisplayName).toList());
                
                for (int i = 0; i < 50; i++) {
                    Clinica clinica = new Clinica();
                    clinica.setNombre(faker.company().name() + " Vet");
                    clinica.setDireccion(faker.address().fullAddress());
                    clinica.setLatitud(10.3910 + (random.nextDouble() * 0.1) - 0.05);
                    clinica.setLongitud(-75.4794 + (random.nextDouble() * 0.1) - 0.05);
                    clinica.setTelefono(faker.phoneNumber().cellPhone());
                    clinica.setHorarioAtencion("Lunes a Sábado: 9 AM - 7 PM");
                    
                    Collections.shuffle(todosLosServicios);
                    clinica.setServiciosOfrecidos(todosLosServicios.subList(0, random.nextInt(3) + 2)); // Asigna entre 2 y 4 servicios
                    clinicasCreadas.add(clinica);
                }
                clinicaRepository.saveAll(clinicasCreadas);
                
                // 5. CREAR CITAS DE PRUEBA
                Cita cita1 = new Cita();
                cita1.setUsuarioId(user.getId());
                cita1.setClinicaId(clinicasCreadas.get(0).getId());
                cita1.setMascotaId(mascota1.getId());
                cita1.setMotivo("Chequeo anual y vacunas.");
                cita1.setEstado("CONFIRMADA");
                cita1.setFechaSolicitud(LocalDateTime.now().minusDays(1));
                cita1.setFechaHoraConfirmada(LocalDateTime.now().plusDays(3));
                
                Cita cita2 = new Cita();
                cita2.setUsuarioId(user.getId());
                cita2.setClinicaId(clinicasCreadas.get(5).getId());
                cita2.setMascotaId(mascota2.getId());
                cita2.setMotivo("Mi gato no quiere comer.");
                cita2.setEstado("COMPLETADA");
                cita2.setFechaSolicitud(LocalDateTime.now().minusDays(12));
                cita2.setFechaHoraConfirmada(LocalDateTime.now().minusDays(10));
                
                citaRepository.saveAll(List.of(cita1, cita2));
                
                System.out.println(">>> Base de datos inicializada con éxito.");
            } else {
                System.out.println(">>> La base de datos ya contiene datos. No se ejecutará la inicialización.");
            }
        };
    }
}