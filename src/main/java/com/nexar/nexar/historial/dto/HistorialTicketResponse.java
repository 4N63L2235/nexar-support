package com.nexar.nexar.historial.dto;

import com.nexar.nexar.historial.model.HistorialTicket;
import com.nexar.nexar.ticket.model.EstadoTicket;

import java.time.LocalDateTime;

public class HistorialTicketResponse {

    private Long id;
    private Long ticketId;
    private String accion;
    private EstadoTicket estadoAnterior;
    private EstadoTicket estadoNuevo;
    private LocalDateTime fecha;
    private Long usuarioId;
    private String usuarioNombre;
    private String usuarioCorreo;

    public HistorialTicketResponse(HistorialTicket historial) {
        this.id = historial.getId();
        this.ticketId = historial.getTicket().getId();
        this.accion = historial.getAccion();
        this.estadoAnterior = historial.getEstadoAnterior();
        this.estadoNuevo = historial.getEstadoNuevo();
        this.fecha = historial.getFecha();
        this.usuarioId = historial.getUsuario().getId();
        this.usuarioNombre = historial.getUsuario().getNombre()
                + " " + historial.getUsuario().getApellidos();
        this.usuarioCorreo = historial.getUsuario().getCorreo();
    }

    public Long getId() {
        return id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public String getAccion() {
        return accion;
    }

    public EstadoTicket getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoTicket getEstadoNuevo() {
        return estadoNuevo;
    }

    public LocalDateTime getFecha() {
        return fecha;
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
}