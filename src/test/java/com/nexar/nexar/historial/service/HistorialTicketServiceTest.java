package com.nexar.nexar.historial.service;

import com.nexar.nexar.historial.repository.HistorialTicketRepository;
import com.nexar.nexar.ticket.service.TicketService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HistorialTicketServiceTest {

    @Mock
    private HistorialTicketRepository historialRepository;

    @Mock
    private TicketService ticketService;

    @InjectMocks
    private HistorialTicketService historialService;

    @Test
    void debeConsultarHistorialCuandoElUsuarioTieneAcceso() {

        when(historialRepository
                .findByTicket_IdOrderByFechaDesc(10L))
                .thenReturn(Collections.emptyList());

        var respuesta = historialService.consultarHistorial(10L);

        assertNotNull(respuesta);
        assertTrue(respuesta.isEmpty());

        verify(ticketService).buscarPorId(10L);

        verify(historialRepository)
                .findByTicket_IdOrderByFechaDesc(10L);
    }

    @Test
    void noDebeConsultarHistorialSiElUsuarioNoTieneAcceso() {

        when(ticketService.buscarPorId(10L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket no encontrado"
                ));

        assertThrows(
                ResponseStatusException.class,
                () -> historialService.consultarHistorial(10L)
        );

        verify(ticketService).buscarPorId(10L);

        verifyNoInteractions(historialRepository);
    }
}