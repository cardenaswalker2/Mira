package com.veterinaria.clinicaapp.model;

import com.veterinaria.clinicaapp.model.enums.Role;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Document(collection = "usuarios")
@Data
@NoArgsConstructor
public class Usuario implements UserDetails {

    @Id
    private String id;
    private String nombre;
    @Indexed(unique = true)
    private String correo;
    private String contrasena;
    private String telefono;
    private Double latitud;
    private Double longitud;
    private Role rol; // Usamos nuestro Enum
    private boolean activo = true;
    private LocalDateTime fechaRegistro;

    // Métodos de UserDetails
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(rol.name()));
    }
    @Override
    public String getPassword() { return this.contrasena; }
    @Override
    public String getUsername() { return this.correo; }
    @Override
    public boolean isAccountNonExpired() { return true; }
    @Override
    public boolean isAccountNonLocked() { return true; }
    @Override
    public boolean isCredentialsNonExpired() { return true; }
    @Override
    public boolean isEnabled() { return this.activo; }
}