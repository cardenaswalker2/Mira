package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Clinica;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ClinicaRepository extends MongoRepository<Clinica, String> {

    // Para la búsqueda pública paginada
    Page<Clinica> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);
    
    // Para el filtro por servicios
    Page<Clinica> findByServiciosOfrecidos(String servicio, Pageable pageable);
}