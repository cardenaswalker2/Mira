package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Mascota;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MascotaRepository extends MongoRepository<Mascota, String> {
    
    // Para encontrar todas las mascotas de un usuario
    List<Mascota> findByUsuarioId(String usuarioId);
}