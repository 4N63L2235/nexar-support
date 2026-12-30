
package com.nexar.nexar.usuario.service;

import com.nexar.nexar.usuario.dto.UsuarioRequest;
import com.nexar.nexar.usuario.dto.UsuarioResponse;
import com.nexar.nexar.usuario.model.RolUsuario;
import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.repository.UsuarioRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::convertirRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return convertirRespuesta(buscarEntidad(id));
    }

    public UsuarioResponse registrarUsuario(UsuarioRequest datos) {

        if (datos.getPassword() == null || datos.getPassword().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña es obligatoria"
            );
        }

        String correo = datos.getCorreo().trim().toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo ya está registrado"
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setCorreo(correo);
        usuario.setPassword(passwordEncoder.encode(datos.getPassword()));

        // El registro público nunca puede crear administradores.
        usuario.setRol(RolUsuario.EMPLEADO);

        return convertirRespuesta(usuarioRepository.save(usuario));
    }

    public UsuarioResponse actualizarUsuario(Long id, UsuarioRequest datos) {

        Usuario usuario = buscarEntidad(id);

        String correo = datos.getCorreo().trim().toLowerCase(Locale.ROOT);

        usuarioRepository.findByCorreo(correo)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "El correo ya pertenece a otro usuario"
                    );
                });

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setCorreo(correo);

        // Solo cambia la contraseña si se envía una nueva.
        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        }

        // El rol nunca se modifica desde este método.
        return convertirRespuesta(usuarioRepository.save(usuario));
    }

    public UsuarioResponse desactivarUsuario(Long id) {

        Usuario usuario = buscarEntidad(id);

        if (!usuario.isActivo()) {
            return convertirRespuesta(usuario);
        }

        // Evita que el administrador cierre su propia cuenta.
        if (esUsuarioAutenticado(usuario)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No puedes desactivar tu propia cuenta"
            );
        }

        // Evita dejar el sistema sin administradores activos.
        if (usuario.getRol() == RolUsuario.ADMIN) {

            long administradoresActivos =
                    usuarioRepository.countByRolAndActivo(RolUsuario.ADMIN, true);

            if (administradoresActivos <= 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No puedes desactivar al último administrador activo"
                );
            }
        }

        usuario.setActivo(false);

        return convertirRespuesta(usuarioRepository.save(usuario));
    }

    public UsuarioResponse reactivarUsuario(Long id) {

        Usuario usuario = buscarEntidad(id);

        if (!usuario.isActivo()) {
            usuario.setActivo(true);
            usuarioRepository.save(usuario);
        }

        return convertirRespuesta(usuario);
    }

    private boolean esUsuarioAutenticado(Usuario usuario) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return usuario.getCorreo().equalsIgnoreCase(authentication.getName());
    }

    private Usuario buscarEntidad(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe un usuario con ID: " + id
                ));
    }

    private UsuarioResponse convertirRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellidos(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.isActivo(),
                usuario.getFechaRegistro()
        );
    }
}
