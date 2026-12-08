
package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.domain.Rol;
import com.jsmcarclub.jsmcarclub.repository.UsuarioRepository;
import com.jsmcarclub.jsmcarclub.repository.RolRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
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
                    "Ingrese un nombre válido.");
        }

        if (correo.length() > 120
                || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "Ingrese un correo electrónico válido.");
        }

        if (contrasena.length() < 8
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres "
                    + "y no superar los 72 bytes.");
        }

        if (telefono.length() > 20) {
            throw new IllegalArgumentException(
                    "El teléfono no puede superar los 20 caracteres.");
        }

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalArgumentException(
                    "Ya existe una cuenta con ese correo electrónico.");
        }

        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new IllegalStateException(
                        "No se encontró el rol CLIENTE"));

        Usuario usuario = new Usuario();

        usuario.setNombre(nombre);
        usuario.setCorreo(correo);
        usuario.setContrasena(passwordEncoder.encode(contrasena));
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
                        "No se encontró el usuario."));

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException(
                    "La cuenta se encuentra inactiva.");
        }

        nombre = nombre.trim();
        telefono = telefono.trim();

        if (nombre.isEmpty() || nombre.length() > 100) {
            throw new IllegalArgumentException(
                    "Ingrese un nombre válido.");
        }

        if (telefono.length() > 20) {
            throw new IllegalArgumentException(
                    "El teléfono no puede superar los 20 caracteres.");
        }

        usuario.setNombre(nombre);
        usuario.setTelefono(telefono);

        return usuarioRepository.saveAndFlush(usuario);
    }
}
