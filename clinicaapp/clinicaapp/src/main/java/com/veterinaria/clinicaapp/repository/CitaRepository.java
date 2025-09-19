package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Cita;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CitaRepository extends MongoRepository<Cita, String> {

    // Para la página "Mis Citas" del usuario
    List<Cita> findByUsuarioId(String usuarioId);
    
    // Para reportes
    long countByFechaSolicitudBetween(LocalDateTime start, LocalDateTime end);
    List<Cita> findAllByFechaSolicitudBetween(LocalDateTime start, LocalDateTime end);
    boolean existsByClinicaIdAndEstadoNotIn(String clinicaId, List<String> estados);
}