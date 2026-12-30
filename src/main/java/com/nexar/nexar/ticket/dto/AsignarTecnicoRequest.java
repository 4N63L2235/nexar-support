
package com.nexar.nexar.ticket.dto;

import jakarta.validation.constraints.NotNull;

public class AsignarTecnicoRequest {

    @NotNull(message = "El ID del técnico es obligatorio")
    private Long tecnicoId;

    public Long getTecnicoId() {
        return tecnicoId;
    }

    public void setTecnicoId(Long tecnicoId) {
        this.tecnicoId = tecnicoId;
    }
}
