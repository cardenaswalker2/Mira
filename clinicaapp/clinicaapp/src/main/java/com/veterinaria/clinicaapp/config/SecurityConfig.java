package com.veterinaria.clinicaapp.config;

import com.veterinaria.clinicaapp.service.IUsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private IUsuarioService usuarioService;

    // AHORA INYECTAMOS EL PASSWORDENCODER QUE ESTÁ DEFINIDO EN OTRO LADO
    @Autowired
    private PasswordEncoder passwordEncoder;


    // Bean que conecta Spring Security con nuestro servicio de usuarios y el encriptador
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider auth = new DaoAuthenticationProvider();
        auth.setUserDetailsService(usuarioService);
        // Usamos la instancia inyectada en lugar de llamar a un método local
        auth.setPasswordEncoder(passwordEncoder);
        return auth;
    }

    // Bean principal que define todas las reglas de seguridad
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Práctica común para deshabilitar CSRF
            .authorizeHttpRequests(authz -> authz
                // Rutas públicas
                .requestMatchers(
                    "/", "/index", "/css/**", "/js/**", "/img/**",
                    "/registro", "/login", "/buscar", "/api/clinicas/**", "/clinica/detalle/**",
                    "/oficina-virtual"
                ).permitAll()
                
                // Rutas protegidas por rol
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/recepcion/**").hasAnyRole("RECEPCIONISTA", "ADMIN")
                .requestMatchers("/usuario/**").hasRole("USER")
                
                // Cualquier otra petición requiere autenticación
                .anyRequest().authenticated()
            )
            .formLogin(formLogin -> formLogin
                .loginPage("/login")
                .defaultSuccessUrl("/default", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );
        return http.build();
    }
}