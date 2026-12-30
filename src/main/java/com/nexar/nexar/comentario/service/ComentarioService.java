package com.nexar.nexar.comentario.service;

import com.nexar.nexar.comentario.dto.ComentarioRequest;
import com.nexar.nexar.comentario.dto.ComentarioResponse;
import com.nexar.nexar.comentario.model.Comentario;
import com.nexar.nexar.comentario.repository.ComentarioRepository;

import com.nexar.nexar.ticket.model.Ticket;
import com.nexar.nexar.ticket.repository.TicketRepository;

import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;

    public ComentarioService(
            ComentarioRepository comentarioRepository,
            TicketRepository ticketRepository,
            UsuarioRepository usuarioRepository) {

        this.comentarioRepository = comentarioRepository;
        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // LISTAR COMENTARIOS
    @Transactional(readOnly = true)
    public List<ComentarioResponse> listarComentarios(Long ticketId) {

        obtenerTicketAutorizado(ticketId);

        return comentarioRepository
                .findByTicket_IdOrderByFechaCreacionAsc(ticketId)
                .stream()
                .map(ComentarioResponse::new)
                .toList();
    }

    // CREAR COMENTARIO
    @Transactional
    public ComentarioResponse crearComentario(
            Long ticketId,
            ComentarioRequest datos) {

        Usuario usuario = obtenerUsuarioActual();

        if (!usuario.isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu cuenta esta desactivada"
            );
        }

        Ticket ticket = obtenerTicketAutorizado(ticketId);

        Comentario comentario = new Comentario();

        comentario.setTicket(ticket);
        comentario.setUsuario(usuario);
        comentario.setMensaje(datos.getMensaje().trim());

        if (comentario.getMensaje().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El mensaje no puede estar vacio"
            );
        }

        Comentario guardado = comentarioRepository.save(comentario);

        return new ComentarioResponse(guardado);
    }

    // OBTENER TICKET SEGUN LOS PERMISOS DEL USUARIO
    private Ticket obtenerTicketAutorizado(Long ticketId) {

        String correo = obtenerCorreoActual();

        if (tieneRol("ADMIN")) {

            return ticketRepository.findById(ticketId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Ticket no encontrado"
                    ));
        }

        if (tieneRol("TECNICO")) {

            return ticketRepository
                    .findByIdAndTecnicoAsignado_Correo(ticketId, correo)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Ticket no encontrado"
                    ));
        }

        return ticketRepository
                .findByIdAndCreador_Correo(ticketId, correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket no encontrado"
                ));
    }

    // OBTENER USUARIO AUTENTICADO
    private Usuario obtenerUsuarioActual() {

        String correo = obtenerCorreoActual();

        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Usuario no encontrado"
                ));
    }

    // OBTENER CORREO DEL TOKEN JWT
    private String obtenerCorreoActual() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no autenticado"
            );
        }

        return authentication.getName();
    }

    // VERIFICAR ROL
    private boolean tieneRol(String rol) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return authentication != null &&
                authentication.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority)
                        .anyMatch(autoridad ->
                                autoridad.equals("ROLE_" + rol));
    }
}