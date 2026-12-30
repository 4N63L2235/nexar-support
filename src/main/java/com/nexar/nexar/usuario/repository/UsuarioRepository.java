
package com.nexar.nexar.usuario.repository;

import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.model.RolUsuario;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    long countByRolAndActivo(RolUsuario rol, boolean activo);
}
