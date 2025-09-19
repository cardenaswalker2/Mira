package com.veterinaria.clinicaapp.controller;

import com.veterinaria.clinicaapp.dto.UsuarioRegistroDTO;
import com.veterinaria.clinicaapp.repository.UsuarioRepository;
import com.veterinaria.clinicaapp.service.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping
public class AuthController {

    @Autowired
    private IUsuarioService usuarioService;
    
    @Autowired
    private UsuarioRepository usuarioRepository;

    // Muestra la página de login personalizada
    @GetMapping("/login")
    public String mostrarPaginaLogin() {
        return "login";
    }

    // Muestra el formulario de registro
    @GetMapping("/registro")
    public String mostrarFormularioRegistro(Model model) {
        model.addAttribute("usuario", new UsuarioRegistroDTO());
        return "registro";
    }

    // Procesa el formulario de registro
    @PostMapping("/registro")
    public String registrarCuentaDeUsuario(@ModelAttribute("usuario") UsuarioRegistroDTO registroDTO, BindingResult result, Model model) {
        
        // Verificación para evitar correos duplicados
        if (usuarioRepository.existsByCorreo(registroDTO.getCorreo())) {
           result.rejectValue("correo", "Ya existe una cuenta registrada con ese correo.");
        }
        
        // (Aquí podrías añadir más validaciones para la contraseña, etc.)
        
        if (result.hasErrors()) {
            model.addAttribute("usuario", registroDTO);
            return "registro";
        }

        usuarioService.guardar(registroDTO);
        return "redirect:/registro?exito";
    }
    
    // Controlador para la redirección después del login
    @GetMapping("/default")
    public String defaultAfterLogin() {
        // Esta lógica se podría mover a un 'AuthenticationSuccessHandler' más adelante
        // Por ahora, la dejamos en HomeController o aquí. Lo moveremos a un controlador
        // de redirección más adelante si es necesario. Por ahora, asumimos que
        // Spring Security maneja la redirección al panel correcto basado en el rol.
        // Spring Security intentará llevar al usuario a la página que intentó acceder
        // antes de hacer login. Si no hay ninguna, irá a la raíz.
        
        // La configuración en SecurityConfig con defaultSuccessUrl se encargará.
        // Pero si queremos lógica personalizada, sería así:
        /*
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }
        return "redirect:/usuario/dashboard";
        */
        
        // Por ahora, la dejaremos simple y que la maneje Spring.
        // El `defaultSuccessUrl` en SecurityConfig redirige aquí.
        // Se necesita un manejador de éxito para redirigir por rol.
        return "redirect:/";
    }
}