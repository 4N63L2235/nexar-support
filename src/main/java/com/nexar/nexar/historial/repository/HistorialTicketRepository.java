
package com.nexar.nexar.historial.repository;

import com.nexar.nexar.historial.model.HistorialTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialTicketRepository
        extends JpaRepository<HistorialTicket, Long> {

    List<HistorialTicket> findByTicket_IdOrderByFechaDesc(Long ticketId);
}
