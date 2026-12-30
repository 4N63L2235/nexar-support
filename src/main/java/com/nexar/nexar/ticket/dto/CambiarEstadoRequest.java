
package com.nexar.nexar.ticket.dto;

import com.nexar.nexar.ticket.model.EstadoTicket;
import jakarta.validation.constraints.NotNull;

public class CambiarEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoTicket estado;

    public EstadoTicket getEstado() {
        return estado;
    }

    public void setEstado(EstadoTicket estado) {
        this.estado = estado;
    }
}
