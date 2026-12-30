
package com.nexar.nexar.usuario.controller;

import com.nexar.nexar.usuario.dto.UsuarioRequest;
import com.nexar.nexar.usuario.dto.UsuarioResponse;
import com.nexar.nexar.usuario.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscarUsuario(@PathVariable Long id) {
        return usuarioService.buscarPorId(id);
    }

    // Registro normal de empleados.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrarUsuario(
            @Valid @RequestBody UsuarioRequest datos) {
        return usuarioService.registrarUsuario(datos);
    }

    // Registro exclusivo de técnicos.
    @PostMapping("/tecnicos")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrarTecnico(
            @Valid @RequestBody UsuarioRequest datos) {
        return usuarioService.registrarTecnico(datos);
    }

    @PutMapping("/{id}")
    public UsuarioResponse actualizarUsuario(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioRequest datos) {
        return usuarioService.actualizarUsuario(id, datos);
    }

    @PatchMapping("/{id}/desactivar")
    public UsuarioResponse desactivarUsuario(@PathVariable Long id) {
        return usuarioService.desactivarUsuario(id);
    }

    @PatchMapping("/{id}/reactivar")
    public UsuarioResponse reactivarUsuario(@PathVariable Long id) {
        return usuarioService.reactivarUsuario(id);
    }
}
