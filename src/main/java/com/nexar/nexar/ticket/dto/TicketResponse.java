
package com.nexar.nexar.ticket.dto;

import com.nexar.nexar.ticket.model.EstadoTicket;
import com.nexar.nexar.ticket.model.PrioridadTicket;
import com.nexar.nexar.ticket.model.Ticket;

import java.time.LocalDateTime;

public class TicketResponse {

    private Long id;
    private String titulo;
    private String descripcion;
    private EstadoTicket estado;
    private PrioridadTicket prioridad;
    private LocalDateTime fechaCreacion;

    private Long creadorId;
    private String creadorNombre;
    private String creadorCorreo;

    private Long tecnicoId;
    private String tecnicoNombre;
    private String tecnicoCorreo;

    public TicketResponse(Ticket ticket) {

        this.id = ticket.getId();
        this.titulo = ticket.getTitulo();
        this.descripcion = ticket.getDescripcion();
        this.estado = ticket.getEstado();
        this.prioridad = ticket.getPrioridad();
        this.fechaCreacion = ticket.getFechaCreacion();

        if (ticket.getCreador() != null) {
            this.creadorId = ticket.getCreador().getId();
            this.creadorNombre =
                    ticket.getCreador().getNombre() + " " +
                    ticket.getCreador().getApellidos();
            this.creadorCorreo = ticket.getCreador().getCorreo();
        }

        if (ticket.getTecnicoAsignado() != null) {
            this.tecnicoId = ticket.getTecnicoAsignado().getId();
            this.tecnicoNombre =
                    ticket.getTecnicoAsignado().getNombre() + " " +
                    ticket.getTecnicoAsignado().getApellidos();
            this.tecnicoCorreo = ticket.getTecnicoAsignado().getCorreo();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public EstadoTicket getEstado() {
        return estado;
    }

    public PrioridadTicket getPrioridad() {
        return prioridad;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public Long getCreadorId() {
        return creadorId;
    }

    public String getCreadorNombre() {
        return creadorNombre;
    }

    public String getCreadorCorreo() {
        return creadorCorreo;
    }

    public Long getTecnicoId() {
        return tecnicoId;
    }

    public String getTecnicoNombre() {
        return tecnicoNombre;
    }

    public String getTecnicoCorreo() {
        return tecnicoCorreo;
    }
}
