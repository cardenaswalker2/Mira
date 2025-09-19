package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Visita;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VisitaRepository extends MongoRepository<Visita, String> {
    
    // Para buscar el historial clínico de una mascota
    List<Visita> findByMascotaIdOrderByFechaVisitaDesc(String mascotaId);
}