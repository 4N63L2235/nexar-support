
package com.nexar.nexar.ticket.repository;

import com.nexar.nexar.ticket.model.Ticket;
import com.nexar.nexar.ticket.model.EstadoTicket;
import com.nexar.nexar.ticket.model.PrioridadTicket;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long>,
        JpaSpecificationExecutor<Ticket> {

    List<Ticket> findByCreador_Correo(String correo);

    List<Ticket> findByTecnicoAsignado_Correo(String correo);

    Optional<Ticket> findByIdAndCreador_Correo(Long id, String correo);

    Optional<Ticket> findByIdAndTecnicoAsignado_Correo(Long id, String correo);

    long countByEstado(EstadoTicket estado);

    long countByPrioridad(PrioridadTicket prioridad);

    // CONTAR TICKETS POR TECNICO
    @Query("""
        SELECT COALESCE(u.nombre, 'Sin nombre'), COUNT(t)
        FROM Ticket t
        LEFT JOIN t.tecnicoAsignado u
        GROUP BY u.id, u.nombre
        """)
    List<Object[]> contarTicketsPorTecnico();

    // CONTAR TICKETS POR PRIORIDAD
    @Query("""
        SELECT t.prioridad, COUNT(t)
        FROM Ticket t
        GROUP BY t.prioridad
        """)
    List<Object[]> contarTicketsPorPrioridad();
}
