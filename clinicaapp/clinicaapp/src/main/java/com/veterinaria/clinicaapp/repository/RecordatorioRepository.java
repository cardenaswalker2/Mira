package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Recordatorio;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface RecordatorioRepository extends MongoRepository<Recordatorio, String> {

    // Para mostrar los recordatorios de una mascota
    List<Recordatorio> findByMascotaId(String mascotaId);

    // Para la tarea programada que busca recordatorios por vencer
    List<Recordatorio> findByFechaProximoRecordatorioBetweenAndRecordatorioEnviadoIsFalse(LocalDate start, LocalDate end);
}