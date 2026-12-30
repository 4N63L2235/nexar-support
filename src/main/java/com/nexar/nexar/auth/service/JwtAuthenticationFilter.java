
package com.nexar.nexar.auth.service;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        final String authorizationHeader =
                request.getHeader("Authorization");

        log.debug("Petición recibida: {}", request.getRequestURI());

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            log.debug("No se recibió un token Bearer válido.");

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {

            if (jwtService.esTokenValido(token)) {

                log.debug("JWT válido.");

                String correo = jwtService.extraerCorreo(token);

                if (SecurityContextHolder.getContext()
                        .getAuthentication() == null) {

                    UserDetails usuario =
                            userDetailsService.loadUserByUsername(correo);

                    log.debug("Usuario autenticado: {}",
                            usuario.getUsername());

                    log.debug("Autoridades asignadas: {}",
                            usuario.getAuthorities());

                    if (usuario.isEnabled()) {

                        UsernamePasswordAuthenticationToken autenticacion =
                                new UsernamePasswordAuthenticationToken(
                                        usuario,
                                        null,
                                        usuario.getAuthorities()
                                );

                        autenticacion.setDetails(
                                new WebAuthenticationDetailsSource()
                                        .buildDetails(request)
                        );

                        SecurityContextHolder.getContext()
                                .setAuthentication(autenticacion);

                        log.debug("Autenticación establecida correctamente.");

                    } else {

                        log.warn("El usuario está deshabilitado.");
                        SecurityContextHolder.clearContext();
                    }
                }

            } else {

                log.warn("JWT inválido o expirado.");
                SecurityContextHolder.clearContext();
            }

        } catch (Exception ex) {

            log.error(
                    "Error al autenticar mediante JWT: {}",
                    ex.getMessage(),
                    ex
            );

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
