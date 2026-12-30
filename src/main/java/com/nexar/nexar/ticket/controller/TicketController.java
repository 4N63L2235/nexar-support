
package com.nexar.nexar.ticket.controller;

import com.nexar.nexar.ticket.dto.TicketRequest;
import com.nexar.nexar.ticket.dto.TicketResponse;
import com.nexar.nexar.ticket.dto.AsignarTecnicoRequest;
import com.nexar.nexar.ticket.dto.CambiarEstadoRequest;
import com.nexar.nexar.ticket.model.EstadoTicket;
import com.nexar.nexar.ticket.model.PrioridadTicket;
import com.nexar.nexar.ticket.service.TicketService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // LISTAR, BUSCAR, FILTRAR Y PAGINAR TICKETS
    @GetMapping
    public Page<TicketResponse> listarTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) EstadoTicket estado,
            @RequestParam(required = false) PrioridadTicket prioridad,
            @RequestParam(required = false) String buscar) {

        return ticketService.listarTickets(
                page,
                size,
                estado,
                prioridad,
                buscar
        );
    }

    // BUSCAR TICKET POR ID
    @GetMapping("/{id}")
    public TicketResponse buscarTicket(@PathVariable Long id) {
        return ticketService.buscarPorId(id);
    }

    // CREAR TICKET
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse crearTicket(
            @Valid @RequestBody TicketRequest datos) {

        return ticketService.crearTicket(datos);
    }

    // ACTUALIZAR TICKET COMPLETO
    @PutMapping("/{id}")
    public TicketResponse actualizarTicket(
            @PathVariable Long id,
            @Valid @RequestBody TicketRequest datos) {

        return ticketService.actualizarTicket(id, datos);
    }

    // CAMBIAR SOLAMENTE EL ESTADO
    @PatchMapping("/{id}/estado")
    public TicketResponse cambiarEstado(
            @PathVariable Long id,
            @Valid @RequestBody CambiarEstadoRequest datos) {

        return ticketService.cambiarEstado(id, datos.getEstado());
    }

    // ASIGNAR TECNICO
    @PatchMapping("/{id}/asignar")
    public TicketResponse asignarTecnico(
            @PathVariable Long id,
            @Valid @RequestBody AsignarTecnicoRequest datos) {

        return ticketService.asignarTecnico(id, datos.getTecnicoId());
    }

    // ELIMINAR TICKET
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarTicket(@PathVariable Long id) {
        ticketService.eliminarTicket(id);
    }
}
