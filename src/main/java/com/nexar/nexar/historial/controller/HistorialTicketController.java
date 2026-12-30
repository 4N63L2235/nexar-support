package com.nexar.nexar.historial.controller;

import com.nexar.nexar.historial.dto.HistorialTicketResponse;
import com.nexar.nexar.historial.service.HistorialTicketService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/historial")
public class HistorialTicketController {

    private final HistorialTicketService historialService;

    public HistorialTicketController(HistorialTicketService historialService) {
        this.historialService = historialService;
    }

    @GetMapping
    public List<HistorialTicketResponse> consultarHistorial(
            @PathVariable Long ticketId) {

        return historialService.consultarHistorial(ticketId);
    }
}
