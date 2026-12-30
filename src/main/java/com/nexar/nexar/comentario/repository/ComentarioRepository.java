package com.nexar.nexar.comentario.repository;

import com.nexar.nexar.comentario.model.Comentario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComentarioRepository
        extends JpaRepository<Comentario, Long> {

    List<Comentario> findByTicket_IdOrderByFechaCreacionAsc(Long ticketId);
}
