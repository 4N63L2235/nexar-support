package com.nexar.nexar.auth.service;

import com.nexar.nexar.auth.dto.LoginRequest;
import com.nexar.nexar.auth.dto.LoginResponse;
import com.nexar.nexar.usuario.model.RolUsuario;
import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.repository.UsuarioRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void configurar() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNombre("Administrador");
        usuario.setApellidos("NEXAR");
        usuario.setCorreo("admin@nexar.com");
        usuario.setPassword("password-encriptado");
        usuario.setRol(RolUsuario.ADMIN);
        usuario.setActivo(true);
    }

    @Test
    void debeIniciarSesionCorrectamente() {

        LoginRequest datos = new LoginRequest();
        datos.setCorreo("admin@nexar.com");
        datos.setPassword("Password123");

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                "Password123",
                "password-encriptado"
        )).thenReturn(true);

        when(jwtService.generarToken(usuario))
                .thenReturn("token-de-prueba");

        LoginResponse respuesta = authService.login(datos);

        assertNotNull(respuesta);
        assertEquals("token-de-prueba", respuesta.getToken());
        assertEquals("Bearer", respuesta.getTipo());
        assertEquals("admin@nexar.com", respuesta.getCorreo());
        assertEquals("ADMIN", respuesta.getRol());

        verify(jwtService).generarToken(usuario);
    }

    @Test
    void debeRechazarCorreoInexistente() {

        LoginRequest datos = new LoginRequest();
        datos.setCorreo("inexistente@nexar.com");
        datos.setPassword("Password123");

        when(usuarioRepository.findByCorreo("inexistente@nexar.com"))
                .thenReturn(Optional.empty());

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(datos)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                excepcion.getStatusCode()
        );

        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void debeRechazarContrasenaIncorrecta() {

        LoginRequest datos = new LoginRequest();
        datos.setCorreo("admin@nexar.com");
        datos.setPassword("Incorrecta123");

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(
                "Incorrecta123",
                "password-encriptado"
        )).thenReturn(false);

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(datos)
        );

        assertEquals(
                HttpStatus.UNAUTHORIZED,
                excepcion.getStatusCode()
        );

        verifyNoInteractions(jwtService);
    }

    @Test
    void debeRechazarCuentaDesactivada() {

        usuario.setActivo(false);

        LoginRequest datos = new LoginRequest();
        datos.setCorreo("admin@nexar.com");
        datos.setPassword("Password123");

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(usuario));

        ResponseStatusException excepcion = assertThrows(
                ResponseStatusException.class,
                () -> authService.login(datos)
        );

        assertEquals(
                HttpStatus.FORBIDDEN,
                excepcion.getStatusCode()
        );

        verifyNoInteractions(passwordEncoder, jwtService);
    }

    @Test
    void debeNormalizarElCorreoAntesDeBuscarlo() {

        LoginRequest datos = new LoginRequest();
        datos.setCorreo("  ADMIN@NEXAR.COM  ");
        datos.setPassword("Password123");

        when(usuarioRepository.findByCorreo("admin@nexar.com"))
                .thenReturn(Optional.of(usuario));

        when(passwordEncoder.matches(any(), any()))
                .thenReturn(true);

        when(jwtService.generarToken(usuario))
                .thenReturn("token-de-prueba");

        LoginResponse respuesta = authService.login(datos);

        assertEquals("admin@nexar.com", respuesta.getCorreo());

        verify(usuarioRepository).findByCorreo("admin@nexar.com");
    }
}