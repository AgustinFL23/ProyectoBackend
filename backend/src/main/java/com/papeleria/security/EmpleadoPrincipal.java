package com.papeleria.security;

import com.papeleria.entity.Empleado;
import com.papeleria.entity.RolEmpleado;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class EmpleadoPrincipal implements UserDetails {

    private final Integer idEmpleado;
    private final String nombre;
    private final String email;
    private final String password;
    private final RolEmpleado rol;
    private final boolean activo;

    public EmpleadoPrincipal(Empleado empleado) {
        this.idEmpleado = empleado.getIdEmpleado();
        this.nombre = empleado.getNombre();
        this.email = empleado.getEmail();
        this.password = empleado.getPassword();
        this.rol = empleado.getRol();
        this.activo = Boolean.TRUE.equals(empleado.getActivo());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}
