
package com.nexar.nexar.ticket.service;

import com.nexar.nexar.ticket.dto.TicketRequest;
import com.nexar.nexar.ticket.dto.TicketResponse;
import com.nexar.nexar.ticket.model.EstadoTicket;
import com.nexar.nexar.ticket.model.PrioridadTicket;
import com.nexar.nexar.ticket.model.Ticket;
import com.nexar.nexar.ticket.repository.TicketRepository;

import com.nexar.nexar.historial.model.HistorialTicket;
import com.nexar.nexar.historial.repository.HistorialTicketRepository;

import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.model.RolUsuario;
import com.nexar.nexar.usuario.repository.UsuarioRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UsuarioRepository usuarioRepository;
    private final HistorialTicketRepository historialRepository;

    public TicketService(
            TicketRepository ticketRepository,
            UsuarioRepository usuarioRepository,
            HistorialTicketRepository historialRepository) {

        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
        this.historialRepository = historialRepository;
    }

    // LISTAR, BUSCAR, FILTRAR Y PAGINAR TICKETS
    @Transactional(readOnly = true)
    public Page<TicketResponse> listarTickets(
            int page,
            int size,
            EstadoTicket estado,
            PrioridadTicket prioridad,
            String buscar) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El numero de pagina no puede ser negativo"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El tamaño de pagina debe estar entre 1 y 100"
            );
        }

        String correo = obtenerCorreoActual();

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "fechaCreacion")
        );

        Specification<Ticket> specification = (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // RESTRICCION POR ROL
            if (tieneRol("TECNICO")) {

                predicates.add(
                        cb.equal(
                                root.join("tecnicoAsignado", JoinType.INNER)
                                        .get("correo"),
                                correo
                        )
                );

            } else if (!tieneRol("ADMIN")) {

                predicates.add(
                        cb.equal(
                                root.join("creador", JoinType.INNER)
                                        .get("correo"),
                                correo
                        )
                );
            }

            // FILTRO POR ESTADO
            if (estado != null) {
                predicates.add(
                        cb.equal(root.get("estado"), estado)
                );
            }

            // FILTRO POR PRIORIDAD
            if (prioridad != null) {
                predicates.add(
                        cb.equal(root.get("prioridad"), prioridad)
                );
            }

            // BUSQUEDA POR TITULO O DESCRIPCION
            if (buscar != null && !buscar.isBlank()) {

                String patron = "%"
                        + buscar.trim().toLowerCase(Locale.ROOT)
                        + "%";

                Predicate porTitulo = cb.like(
                        cb.lower(root.<String>get("titulo")),
                        patron
                );

                Predicate porDescripcion = cb.like(
                        cb.lower(root.<String>get("descripcion")),
                        patron
                );

                predicates.add(
                        cb.or(porTitulo, porDescripcion)
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return ticketRepository.findAll(specification, pageable)
                .map(TicketResponse::new);
    }

    // BUSCAR TICKET
    @Transactional(readOnly = true)
    public TicketResponse buscarPorId(Long id) {
        return new TicketResponse(obtenerTicketAutorizado(id));
    }

    // CREAR TICKET
    @Transactional
    public TicketResponse crearTicket(TicketRequest datos) {

        Usuario creador = obtenerUsuarioActual();

        if (!creador.isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Tu cuenta esta desactivada"
            );
        }

        Ticket ticket = new Ticket();
        ticket.setTitulo(datos.getTitulo().trim());
        ticket.setDescripcion(datos.getDescripcion().trim());
        ticket.setCreador(creador);
        ticket.setEstado(EstadoTicket.ABIERTO);

        ticket.setPrioridad(
                datos.getPrioridad() != null
                        ? datos.getPrioridad()
                        : PrioridadTicket.MEDIA
        );

        Ticket guardado = ticketRepository.save(ticket);

        registrarHistorial(
                guardado,
                creador,
                "CREACION",
                null,
                EstadoTicket.ABIERTO
        );

        return new TicketResponse(guardado);
    }

    // ACTUALIZAR TICKET COMPLETO
    @Transactional
    public TicketResponse actualizarTicket(Long id, TicketRequest datos) {

        Ticket ticket = obtenerTicketAutorizado(id);
        Usuario usuario = obtenerUsuarioActual();

        EstadoTicket estadoAnterior = ticket.getEstado();

        if (tieneRol("ADMIN")) {

            ticket.setTitulo(datos.getTitulo().trim());
            ticket.setDescripcion(datos.getDescripcion().trim());

            if (datos.getEstado() != null) {
                validarTransicion(ticket.getEstado(), datos.getEstado());
                ticket.setEstado(datos.getEstado());
            }

            if (datos.getPrioridad() != null) {
                ticket.setPrioridad(datos.getPrioridad());
            }

        } else if (tieneRol("TECNICO")) {

            if (datos.getEstado() != null) {
                validarTransicion(ticket.getEstado(), datos.getEstado());
                ticket.setEstado(datos.getEstado());
            }

        } else {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para actualizar este ticket"
            );
        }

        Ticket actualizado = ticketRepository.save(ticket);

        if (estadoAnterior != actualizado.getEstado()) {
            registrarHistorial(
                    actualizado,
                    usuario,
                    "CAMBIO_ESTADO",
                    estadoAnterior,
                    actualizado.getEstado()
            );
        }

        return new TicketResponse(actualizado);
    }

    // CAMBIAR SOLAMENTE EL ESTADO
    @Transactional
    public TicketResponse cambiarEstado(Long id, EstadoTicket nuevoEstado) {

        if (nuevoEstado == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El estado es obligatorio"
            );
        }

        Ticket ticket = obtenerTicketAutorizado(id);
        Usuario usuario = obtenerUsuarioActual();

        if (!tieneRol("ADMIN") && !tieneRol("TECNICO")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para cambiar el estado"
            );
        }

        EstadoTicket estadoAnterior = ticket.getEstado();

        validarTransicion(estadoAnterior, nuevoEstado);

        ticket.setEstado(nuevoEstado);

        Ticket actualizado = ticketRepository.save(ticket);

        if (estadoAnterior != nuevoEstado) {
            registrarHistorial(
                    actualizado,
                    usuario,
                    "CAMBIO_ESTADO",
                    estadoAnterior,
                    nuevoEstado
            );
        }

        return new TicketResponse(actualizado);
    }

    // ASIGNAR TECNICO
    @Transactional
    public TicketResponse asignarTecnico(Long ticketId, Long tecnicoId) {

        if (!tieneRol("ADMIN")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo ADMIN puede asignar tecnicos"
            );
        }

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe el ticket con ID: " + ticketId
                ));

        Usuario tecnico = usuarioRepository.findById(tecnicoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe el usuario con ID: " + tecnicoId
                ));

        if (tecnico.getRol() != RolUsuario.TECNICO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El usuario seleccionado no tiene el rol TECNICO"
            );
        }

        if (!tecnico.isActivo()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No puedes asignar un tecnico inactivo"
            );
        }

        Usuario administrador = obtenerUsuarioActual();
        EstadoTicket estadoAnterior = ticket.getEstado();

        validarTransicion(estadoAnterior, EstadoTicket.ASIGNADO);

        ticket.setTecnicoAsignado(tecnico);
        ticket.setEstado(EstadoTicket.ASIGNADO);

        Ticket actualizado = ticketRepository.save(ticket);

        registrarHistorial(
                actualizado,
                administrador,
                "ASIGNACION_TECNICO",
                estadoAnterior,
                EstadoTicket.ASIGNADO
        );

        return new TicketResponse(actualizado);
    }

    // ELIMINAR TICKET (ELIMINACION LOGICA)
    @Transactional
    public void eliminarTicket(Long id) {

        if (!tieneRol("ADMIN")) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo ADMIN puede eliminar tickets"
            );
        }

        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un ticket con ID: " + id
                ));

        Usuario administrador = obtenerUsuarioActual();

        EstadoTicket estadoAnterior = ticket.getEstado();

        ticket.setEliminado(true);
        ticket.setFechaEliminacion(LocalDateTime.now());

        ticketRepository.save(ticket);

        registrarHistorial(
                ticket,
                administrador,
                "ELIMINACION",
                estadoAnterior,
                null
        );
    }

    // VALIDAR TRANSICIONES DE ESTADO
    private void validarTransicion(
            EstadoTicket estadoActual,
            EstadoTicket nuevoEstado) {

        if (estadoActual == nuevoEstado) {
            return;
        }

        boolean permitido = switch (estadoActual) {

            case ABIERTO ->
                    nuevoEstado == EstadoTicket.ASIGNADO;

            case ASIGNADO ->
                    nuevoEstado == EstadoTicket.EN_PROCESO;

            case EN_PROCESO ->
                    nuevoEstado == EstadoTicket.RESUELTO;

            case RESUELTO ->
                    nuevoEstado == EstadoTicket.CERRADO ||
                    nuevoEstado == EstadoTicket.EN_PROCESO;

            case CERRADO -> false;
        };

        if (!permitido) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transicion no permitida: "
                            + estadoActual + " -> " + nuevoEstado
            );
        }
    }

    // REGISTRAR MOVIMIENTO EN EL HISTORIAL
    private void registrarHistorial(
            Ticket ticket,
            Usuario usuario,
            String accion,
            EstadoTicket estadoAnterior,
            EstadoTicket estadoNuevo) {

        HistorialTicket historial = new HistorialTicket();

        historial.setTicket(ticket);
        historial.setUsuario(usuario);
        historial.setAccion(accion);
        historial.setEstadoAnterior(estadoAnterior);
        historial.setEstadoNuevo(estadoNuevo);

        historialRepository.save(historial);
    }

    // OBTENER USUARIO AUTENTICADO
    private Usuario obtenerUsuarioActual() {

        String correo = obtenerCorreoActual();

        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontro el usuario autenticado"
                ));
    }

    // VERIFICAR PROPIEDAD Y ACCESO
    private Ticket obtenerTicketAutorizado(Long id) {

        String correo = obtenerCorreoActual();

        if (tieneRol("ADMIN")) {
            return ticketRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "No existe el ticket con ID: " + id
                    ));
        }

        if (tieneRol("TECNICO")) {
            return ticketRepository.findByIdAndTecnicoAsignado_Correo(id, correo)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Ticket no encontrado"
                    ));
        }

        return ticketRepository.findByIdAndCreador_Correo(id, correo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Ticket no encontrado"
                ));
    }

    // OBTENER CORREO AUTENTICADO
    private String obtenerCorreoActual() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuario no autenticado"
            );
        }

        return authentication.getName();
    }

    // COMPROBAR ROL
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
