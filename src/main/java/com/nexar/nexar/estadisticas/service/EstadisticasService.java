
package com.nexar.nexar.estadisticas.service;

import com.nexar.nexar.estadisticas.dto.EstadisticasResponse;
import com.nexar.nexar.ticket.model.EstadoTicket;
import com.nexar.nexar.ticket.model.PrioridadTicket;
import com.nexar.nexar.ticket.repository.TicketRepository;

import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class EstadisticasService {

    private final TicketRepository ticketRepository;

    public EstadisticasService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public EstadisticasResponse obtenerEstadisticas() {

        EstadisticasResponse respuesta = new EstadisticasResponse();

        long total = ticketRepository.count();

        long abiertos = ticketRepository.countByEstado(EstadoTicket.ABIERTO);
        long asignados = ticketRepository.countByEstado(EstadoTicket.ASIGNADO);
        long enProceso = ticketRepository.countByEstado(EstadoTicket.EN_PROCESO);
        long resueltos = ticketRepository.countByEstado(EstadoTicket.RESUELTO);
        long cerrados = ticketRepository.countByEstado(EstadoTicket.CERRADO);

        respuesta.setTotalTickets(total);
        respuesta.setAbiertos(abiertos);
        respuesta.setAsignados(asignados);
        respuesta.setEnProceso(enProceso);
        respuesta.setResueltos(resueltos);
        respuesta.setCerrados(cerrados);

        Map<String, Long> prioridades = new LinkedHashMap<>();

        for (PrioridadTicket prioridad : PrioridadTicket.values()) {
            prioridades.put(
                prioridad.name(),
                ticketRepository.countByPrioridad(prioridad)
            );
        }

        respuesta.setTicketsPorPrioridad(prioridades);

        Map<String, Long> tecnicos = new LinkedHashMap<>();

        for (Object[] fila : ticketRepository.contarTicketsPorTecnico()) {
            String nombre = String.valueOf(fila[0]);
            Long cantidad = ((Number) fila[1]).longValue();

            tecnicos.put(nombre, cantidad);
        }

        respuesta.setTicketsPorTecnico(tecnicos);

        long finalizados = resueltos + cerrados;

        double porcentaje = total == 0
            ? 0
            : (finalizados * 100.0) / total;

        respuesta.setPorcentajeResolucion(
            Math.round(porcentaje * 100.0) / 100.0
        );

        return respuesta;
    }
}
