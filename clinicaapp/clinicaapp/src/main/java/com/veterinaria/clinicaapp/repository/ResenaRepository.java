package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Resena;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ResenaRepository extends MongoRepository<Resena, String> {

    // Para mostrar todas las reseñas en el perfil de una clínica
    List<Resena> findByClinicaId(String clinicaId);

    // Para evitar que un usuario deje más de una reseña por clínica
    boolean existsByClinicaIdAndUsuarioId(String clinicaId, String usuarioId);
}