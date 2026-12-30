
package com.nexar.nexar.config;

import com.nexar.nexar.usuario.model.RolUsuario;
import com.nexar.nexar.usuario.model.Usuario;
import com.nexar.nexar.usuario.repository.UsuarioRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@ConditionalOnProperty(
        prefix = "nexar.bootstrap.admin",
        name = "enabled",
        havingValue = "true"
)
public class InitialAdminInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;

    @org.springframework.beans.factory.annotation.Value(
            "${nexar.bootstrap.admin.email}"
    )
    private String email;

    @org.springframework.beans.factory.annotation.Value(
            "${nexar.bootstrap.admin.password}"
    )
    private String password;

    @org.springframework.beans.factory.annotation.Value(
            "${nexar.bootstrap.admin.nombre}"
    )
    private String nombre;

    @org.springframework.beans.factory.annotation.Value(
            "${nexar.bootstrap.admin.apellidos}"
    )
    private String apellidos;

    public InitialAdminInitializer(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (!StringUtils.hasText(email)
                || !StringUtils.hasText(password)
                || !StringUtils.hasText(nombre)
                || !StringUtils.hasText(apellidos)) {
            throw new IllegalStateException(
                    "Faltan datos para crear el administrador inicial."
            );
        }

        if (usuarioRepository.countByRolAndActivo(
                RolUsuario.ADMIN, true
        ) > 0) {
            System.out.println(
                    "NEXAR: Ya existe un administrador activo. "
                    + "No se creará otro."
            );
            return;
        }

        String correoNormalizado = email.trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correoNormalizado)) {
            throw new IllegalStateException(
                    "El correo configurado ya pertenece a un usuario."
            );
        }

        Usuario admin = new Usuario();

        admin.setNombre(nombre.trim());
        admin.setApellidos(apellidos.trim());
        admin.setCorreo(correoNormalizado);
        admin.setPassword(
                new BCryptPasswordEncoder().encode(password)
        );
        admin.setRol(RolUsuario.ADMIN);
        admin.setActivo(true);

        usuarioRepository.save(admin);

        System.out.println(
                "NEXAR: Administrador inicial creado correctamente."
        );
    }
}
