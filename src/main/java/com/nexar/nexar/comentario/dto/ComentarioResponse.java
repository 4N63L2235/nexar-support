package com.nexar.nexar.comentario.dto;

import com.nexar.nexar.comentario.model.Comentario;

import java.time.LocalDateTime;

public class ComentarioResponse {

    private Long id;
    private Long ticketId;
    private String mensaje;
    private LocalDateTime fechaCreacion;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioCorreo;
    private String rol;

    public ComentarioResponse(Comentario comentario) {

        this.id = comentario.getId();
        this.ticketId = comentario.getTicket().getId();
        this.mensaje = comentario.getMensaje();
        this.fechaCreacion = comentario.getFechaCreacion();

        this.usuarioId = comentario.getUsuario().getId();

        this.usuarioNombre =
                comentario.getUsuario().getNombre() + " " +
                comentario.getUsuario().getApellidos();

        this.usuarioCorreo = comentario.getUsuario().getCorreo();

        this.rol = comentario.getUsuario().getRol().name();
    }

    public Long getId() {
        return id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getUsuarioNombre() {
        return usuarioNombre;
    }

    public String getUsuarioCorreo() {
        return usuarioCorreo;
    }

    public String getRol() {
        return rol;
    }
}