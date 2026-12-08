package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.domain.Rol;
import com.jsmcarclub.jsmcarclub.repository.UsuarioRepository;
import com.jsmcarclub.jsmcarclub.repository.RolRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final MensajeService mensajeService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            MensajeService mensajeService) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.mensajeService = mensajeService;
    }

    public List<Usuario> listar() {

        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Long id) {

        return usuarioRepository.findById(id).orElse(null);
    }

    public Usuario buscarPorCorreo(String correo) {

        return usuarioRepository.findByCorreo(correo).orElse(null);
    }

    public Usuario guardar(Usuario usuario) {

        return usuarioRepository.save(usuario);
    }

    public void eliminar(Long id) {

        usuarioRepository.deleteById(id);
    }

    public Usuario registrarCliente(
            String nombre,
            String correo,
            String contrasena,
            String telefono) {

        nombre = nombre.trim();
        correo = correo.trim().toLowerCase(Locale.ROOT);
        telefono = telefono.trim();

        if (nombre.isEmpty() || nombre.length() > 100) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidName"));
        }

        if (correo.length() > 120
                || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidEmail"));
        }

        if (contrasena.length() < 8
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidPassword"));
        }

        if (telefono.length() > 20) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidPhone"));
        }

        if (usuarioRepository.existsByCorreo(correo)) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.emailExists"));
        }

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el rol CLIENTE"));

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasena(
                passwordEncoder.encode(contrasena));
        usuario.setTelefono(telefono);
        usuario.setActivo(true);
        usuario.setRol(rolCliente);

        return usuarioRepository.saveAndFlush(usuario);
    }

    public Usuario actualizarPerfil(
            String correoActual,
            String nombre,
            String telefono) {

        Usuario usuario = usuarioRepository
                .findByCorreo(correoActual)
                .orElseThrow(() -> new IllegalArgumentException(
                        mensajeService.obtener("error.userNotFound")));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.userInactive"));
        }

        nombre = nombre.trim();
        telefono = telefono.trim();

        if (nombre.isEmpty() || nombre.length() > 100) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidName"));
        }

        if (telefono.length() > 20) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidPhone"));
        }

        usuario.setNombre(nombre);
        usuario.setTelefono(telefono);

        return usuarioRepository.saveAndFlush(usuario);
    }

    @Transactional
    public Usuario actualizarUsuarioAdministrativo(
            Long id,
            String nombre,
            String telefono,
            Long rolId,
            boolean activo,
            String correoAdministrador) {

        Usuario administrador = usuarioRepository
                .findByCorreo(correoAdministrador)
                .orElseThrow(() -> new IllegalArgumentException(
                        mensajeService.obtener("error.adminNotFound")));

        if (!Boolean.TRUE.equals(administrador.getActivo())
                || !"ADMINISTRADOR".equals(
                        administrador.getRol().getNombre())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.userPermission"));
        }

        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        mensajeService.obtener(
                                "error.selectedUserNotFound")));

        nombre = nombre.trim();
        telefono = telefono.trim();

        if (nombre.isEmpty() || nombre.length() > 100) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidName"));
        }

        if (telefono.length() > 20) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidPhone"));
        }

        Rol rol = rolRepository.findById(rolId)
                .orElseThrow(() -> new IllegalArgumentException(
                        mensajeService.obtener("error.roleNotFound")));

        if (!List.of("ADMINISTRADOR", "COLABORADOR", "CLIENTE")
                .contains(rol.getNombre())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("error.invalidRole"));
        }

        if (usuario.getId().equals(administrador.getId())) {

            if (!activo) {

                throw new IllegalArgumentException(
                        mensajeService.obtener(
                                "error.deactivateOwnAccount"));
            }

            if (!"ADMINISTRADOR".equals(rol.getNombre())) {

                throw new IllegalArgumentException(
                        mensajeService.obtener(
                                "error.removeOwnAdminRole"));
            }
        }

        usuario.setNombre(nombre);
        usuario.setTelefono(telefono);
        usuario.setRol(rol);
        usuario.setActivo(activo);

        return usuarioRepository.saveAndFlush(usuario);
    }
}