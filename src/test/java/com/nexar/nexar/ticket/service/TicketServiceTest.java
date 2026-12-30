
package com.nexar.nexar.ticket.service;

import com.nexar.nexar.historial.model.HistorialTicket;
import com.nexar.nexar.historial.repository.HistorialTicketRepository;
import com.nexar.nexar.ticket.dto.TicketRequest;
import com.nexar.nexar.ticket.dto.TicketResponse;
import com.nexar.nexar.ticket.model.EstadoTicket;
import com.nexar.nexar.ticket.model.PrioridadTicket;
import com.nexar.nexar.ticket.model.Ticket;
import com.nexar.nexar.ticket.repository.TicketRepository;
import com.nexar.nexar.usuario.model.RolUsuario;
import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.repository.UsuarioRepository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private HistorialTicketRepository historialRepository;

    @InjectMocks
    private TicketService ticketService;

    private Usuario administrador;
    private Usuario tecnico;

    @BeforeEach
    void configurar() {

        administrador = crearUsuario(
                1L,
                "admin@nexar.com",
                RolUsuario.ADMIN
        );

        tecnico = crearUsuario(
                2L,
                "tecnico@nexar.com",
                RolUsuario.TECNICO
        );

        autenticar("admin@nexar.com", "ADMIN");
    }

    @AfterEach
    void limpiarSeguridad() {
        SecurityContextHolder.clearContext();
    }

    private Usuario crearUsuario(
            Long id,
            String correo,
            RolUsuario rol
    ) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNombre("Usuario");
        usuario.setApellidos("NEXAR");
        usuario.setCorreo(correo);
        usuario.setPassword("password-encriptado");
        usuario.setRol(rol);
        usuario.setActivo(true);
        return usuario;
    }

    private void autenticar(String correo, String rol) {

        var autenticacion =
                new UsernamePasswordAuthenticationToken(
                        correo,
                        null,
                        List.of(
                                new SimpleGrantedAuthority("ROLE_" + rol)
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(autenticacion);
    }

    private Ticket crearTicket() {

        Ticket ticket = new Ticket();
        ticket.setId(10L);
        ticket.setTitulo("Falla de conexion");
        ticket.setDescripcion("No hay conexion de red");
        ticket.setEstado(EstadoTicket.ABIERTO);
        ticket.setPrioridad(PrioridadTicket.MEDIA);
        ticket.setCreador(administrador);

        return ticket;
    }

    @Test
    void debeCrearTicketCorrectamente() {

        TicketRequest datos = new TicketRequest();
        datos.setTitulo("Falla de impresora");
        datos.setDescripcion("La impresora no responde");
        datos.setPrioridad(PrioridadTicket.ALTA);

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(administrador));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocacion -> {
                    Ticket ticket = invocacion.getArgument(0);
                    ticket.setId(20L);
                    return ticket;
                });

        TicketResponse respuesta = ticketService.crearTicket(datos);

        assertNotNull(respuesta);
        assertEquals(20L, respuesta.getId());
        assertEquals("Falla de impresora", respuesta.getTitulo());
        assertEquals(EstadoTicket.ABIERTO, respuesta.getEstado());
        assertEquals(PrioridadTicket.ALTA, respuesta.getPrioridad());

        verify(ticketRepository).save(any(Ticket.class));
        verify(historialRepository).save(any(HistorialTicket.class));
    }

    @Test
    void debeAsignarTecnicoCorrectamente() {

        Ticket ticket = crearTicket();

        when(ticketRepository.findById(10L))
                .thenReturn(Optional.of(ticket));

        when(usuarioRepository.findById(2L))
                .thenReturn(Optional.of(tecnico));

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(administrador));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        TicketResponse respuesta =
                ticketService.asignarTecnico(10L, 2L);

        assertEquals(EstadoTicket.ASIGNADO, respuesta.getEstado());
        assertEquals(2L, respuesta.getTecnicoId());

        verify(historialRepository).save(any(HistorialTicket.class));
    }

    @Test
    void debeRechazarAsignacionDeUsuarioQueNoEsTecnico() {

        Usuario empleado = crearUsuario(
                3L,
                "empleado@nexar.com",
                RolUsuario.EMPLEADO
        );

        when(ticketRepository.findById(10L))
                .thenReturn(Optional.of(crearTicket()));

        when(usuarioRepository.findById(3L))
                .thenReturn(Optional.of(empleado));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> ticketService.asignarTecnico(10L, 3L)
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                excepcion.getStatusCode()
        );

        verify(ticketRepository, never()).save(any());
    }

    @Test
    void debeCambiarEstadoYRegistrarHistorial() {

        Ticket ticket = crearTicket();

        when(ticketRepository.findById(10L))
                .thenReturn(Optional.of(ticket));

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(administrador));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        TicketResponse respuesta =
                ticketService.cambiarEstado(
                        10L,
                        EstadoTicket.ASIGNADO
                );

        assertEquals(EstadoTicket.ASIGNADO, respuesta.getEstado());

        verify(historialRepository).save(any(HistorialTicket.class));
    }

    @Test
    void debeRechazarTransicionDeEstadoNoPermitida() {

        Ticket ticket = crearTicket();

        when(ticketRepository.findById(10L))
                .thenReturn(Optional.of(ticket));

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(administrador));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> ticketService.cambiarEstado(
                        10L,
                        EstadoTicket.CERRADO
                )
        );

        assertEquals(
                HttpStatus.BAD_REQUEST,
                excepcion.getStatusCode()
        );

        verify(ticketRepository, never()).save(any());
        verifyNoInteractions(historialRepository);
    }

    @Test
    void debeEliminarTicketDeFormaLogica() {

        Ticket ticket = crearTicket();

        when(ticketRepository.findById(10L))
                .thenReturn(Optional.of(ticket));

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(administrador));

        when(ticketRepository.save(any(Ticket.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        ticketService.eliminarTicket(10L);

        assertTrue(ticket.isEliminado());
        assertNotNull(ticket.getFechaEliminacion());

        verify(ticketRepository).save(ticket);
        verify(historialRepository).save(any(HistorialTicket.class));
    }

    @Test
    void debeImpedirQueUnTecnicoElimineTickets() {

        autenticar("tecnico@nexar.com", "TECNICO");

        assertThrows(
                ResponseStatusException.class,
                () -> ticketService.eliminarTicket(10L)
        );

        verifyNoInteractions(ticketRepository);
        verifyNoInteractions(historialRepository);
    }

    @Test
    void debeImpedirQueUnEmpleadoCambieElEstado() {

        autenticar("empleado@nexar.com", "EMPLEADO");

        Ticket ticket = crearTicket();

        when(ticketRepository.findByIdAndCreador_Correo(
                10L,
                "empleado@nexar.com"
        )).thenReturn(Optional.of(ticket));

        assertThrows(
                ResponseStatusException.class,
                () -> ticketService.cambiarEstado(
                        10L,
                        EstadoTicket.ASIGNADO
                )
        );

        verify(ticketRepository, never()).save(any());
    }
}
