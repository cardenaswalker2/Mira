package com.veterinaria.clinicaapp.service;

import com.veterinaria.clinicaapp.dto.UsuarioRegistroDTO;
import com.veterinaria.clinicaapp.model.Usuario;
import org.springframework.security.core.userdetails.UserDetailsService;

public interface IUsuarioService extends UserDetailsService {
    Usuario guardar(UsuarioRegistroDTO registroDTO);
    Usuario getUsuarioAutenticado(); // NUEVO MÉTODO
    void actualizarPerfil(Usuario usuario);
}