package com.veterinaria.clinicaapp.service;

import com.veterinaria.clinicaapp.dto.UsuarioRegistroDTO;
import com.veterinaria.clinicaapp.model.Usuario;
import com.veterinaria.clinicaapp.model.enums.Role;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UsuarioServiceImpl implements IUsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Este método es utilizado por Spring Security para cargar un usuario
     * por su nombre de usuario (en nuestro caso, el correo) durante el proceso de login.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByCorreo(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario o contraseña inválidos."));
        
        if (!usuario.isEnabled()) {
             throw new UsernameNotFoundException("La cuenta para el usuario " + username + " está desactivada.");
        }
        return usuario;
    }

    /**
     * Guarda un nuevo usuario en la base de datos a partir de los datos
     * del formulario de registro (DTO).
     */
    @Override
    public Usuario guardar(UsuarioRegistroDTO registroDTO) {
        Usuario usuario = new Usuario();
        usuario.setNombre(registroDTO.getNombre());
        usuario.setCorreo(registroDTO.getCorreo());
        usuario.setContrasena(passwordEncoder.encode(registroDTO.getContrasena())); // Encriptamos la contraseña
        usuario.setTelefono(registroDTO.getTelefono());
        usuario.setLatitud(registroDTO.getLatitud());
        usuario.setLongitud(registroDTO.getLongitud());
        usuario.setRol(Role.ROLE_USER);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    /**
     * Obtiene el objeto Usuario completo de la persona que ha iniciado sesión.
     * Útil en los controladores para obtener los datos del usuario actual.
     */
    @Override
    public Usuario getUsuarioAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        String correo = auth.getName();
        return usuarioRepository.findByCorreo(correo).orElse(null);
    }

    @Override
public void actualizarPerfil(Usuario usuarioForm) {
    // Buscamos el usuario en la BD para asegurarnos de que existe
    Usuario usuarioDB = usuarioRepository.findById(usuarioForm.getId()).orElse(null);
    if (usuarioDB != null) {
        // Actualizamos solo los campos permitidos
        usuarioDB.setNombre(usuarioForm.getNombre());
        usuarioDB.setTelefono(usuarioForm.getTelefono());
        usuarioDB.setLatitud(usuarioForm.getLatitud());
        usuarioDB.setLongitud(usuarioForm.getLongitud());
        
        // Guardamos el objeto actualizado
        usuarioRepository.save(usuarioDB);
    }
    // Si no se encuentra el usuario, podríamos lanzar una excepción
}
}