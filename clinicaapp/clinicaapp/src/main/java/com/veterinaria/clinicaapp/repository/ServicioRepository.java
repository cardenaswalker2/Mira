package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Servicio;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServicioRepository extends MongoRepository<Servicio, String> {
    // No necesita métodos personalizados por ahora
}