package com.veterinaria.clinicaapp.repository;

import com.veterinaria.clinicaapp.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends MongoRepository<Usuario, String> {

    // Usado por Spring Security para el login
    Optional<Usuario> findByCorreo(String correo);

    // Usado en el registro para evitar correos duplicados
    boolean existsByCorreo(String correo);
    
    // Usado para reportes
    long countByFechaRegistroBetween(LocalDateTime start, LocalDateTime end);
    List<Usuario> findAllByFechaRegistroBetween(LocalDateTime start, LocalDateTime end);
}