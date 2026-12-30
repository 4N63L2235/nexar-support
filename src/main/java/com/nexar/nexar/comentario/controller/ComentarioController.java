package com.nexar.nexar.comentario.controller;

import com.nexar.nexar.comentario.dto.ComentarioRequest;
import com.nexar.nexar.comentario.dto.ComentarioResponse;
import com.nexar.nexar.comentario.service.ComentarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comentarios")
public class ComentarioController {

    private final ComentarioService comentarioService;

    public ComentarioController(ComentarioService comentarioService) {
        this.comentarioService = comentarioService;
    }

    // LISTAR COMENTARIOS DE UN TICKET
    @GetMapping
    public List<ComentarioResponse> listarComentarios(
            @PathVariable Long ticketId) {

        return comentarioService.listarComentarios(ticketId);
    }

    // PUBLICAR COMENTARIO
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ComentarioResponse crearComentario(
            @PathVariable Long ticketId,
            @Valid @RequestBody ComentarioRequest datos) {

        return comentarioService.crearComentario(ticketId, datos);
    }
}