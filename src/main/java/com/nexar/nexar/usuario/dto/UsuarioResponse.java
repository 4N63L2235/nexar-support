
package com.nexar.nexar.usuario.dto;

import com.nexar.nexar.usuario.model.RolUsuario;
import java.time.LocalDateTime;

public class UsuarioResponse {

    private Long id;
    private String nombre;
    private String apellidos;
    private String correo;
    private RolUsuario rol;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    public UsuarioResponse(
            Long id,
            String nombre,
            String apellidos,
            String correo,
            RolUsuario rol,
            boolean activo,
            LocalDateTime fechaRegistro) {

        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.correo = correo;
        this.rol = rol;
        this.activo = activo;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }
}
