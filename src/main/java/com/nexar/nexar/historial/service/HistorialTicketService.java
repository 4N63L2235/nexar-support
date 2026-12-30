package com.nexar.nexar.historial.service;

import com.nexar.nexar.historial.dto.HistorialTicketResponse;
import com.nexar.nexar.historial.repository.HistorialTicketRepository;
import com.nexar.nexar.ticket.service.TicketService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class HistorialTicketService {

    private final HistorialTicketRepository historialRepository;
    private final TicketService ticketService;

    public HistorialTicketService(
            HistorialTicketRepository historialRepository,
            TicketService ticketService) {
        this.historialRepository = historialRepository;
        this.ticketService = ticketService;
    }

    @Transactional(readOnly = true)
    public List<HistorialTicketResponse> consultarHistorial(Long ticketId) {

        // Comprueba que el usuario tenga acceso al ticket.
        ticketService.buscarPorId(ticketId);

        return historialRepository
                .findByTicket_IdOrderByFechaDesc(ticketId)
                .stream()
                .map(HistorialTicketResponse::new)
                .toList();
    }
}