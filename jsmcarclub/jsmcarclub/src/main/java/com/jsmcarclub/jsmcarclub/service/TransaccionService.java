
package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Transaccion;
import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.repository.TransaccionRepository;
import com.jsmcarclub.jsmcarclub.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class TransaccionService {

    private final TransaccionRepository transaccionRepository;
    private final UsuarioRepository usuarioRepository;
    private final EntityManager entityManager;

    public TransaccionService(
            TransaccionRepository transaccionRepository,
            UsuarioRepository usuarioRepository,
            EntityManager entityManager) {

        this.transaccionRepository = transaccionRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
    }

    public List<Transaccion> listar() {
        return transaccionRepository.findAll();
    }

    public Transaccion buscarPorId(Long id) {
        return transaccionRepository.findById(id).orElse(null);
    }

    public List<Transaccion> listarPorVehiculo(Long vehiculoId) {
        return transaccionRepository.findByVehiculoId(vehiculoId);
    }

    public Transaccion guardar(Transaccion transaccion) {
        return transaccionRepository.save(transaccion);
    }

    public List<Transaccion> listarPorEstado(String estado) {
        return transaccionRepository.findByEstado(estado);
    }

    @Transactional
    public Transaccion registrarPublicacionPremium(
            Long vehiculoId,
            Double monto,
            String metodoPago,
            String correoUsuario) {

        Usuario usuario = usuarioRepository
                .findByCorreo(correoUsuario)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró el usuario autenticado."));

        if (!Boolean.TRUE.equals(usuario.getActivo())
                || !List.of("ADMINISTRADOR", "COLABORADOR")
                        .contains(usuario.getRol().getNombre())) {

            throw new IllegalArgumentException(
                    "No tiene permisos para registrar transacciones.");
        }

        if (monto == null
                || !Double.isFinite(monto)
                || monto <= 0) {

            throw new IllegalArgumentException(
                    "El monto debe ser mayor que cero.");
        }

        if (metodoPago == null) {

            throw new IllegalArgumentException(
                    "Seleccione un método de pago.");
        }

        metodoPago = metodoPago.trim()
                .toUpperCase(Locale.ROOT);

        if (!List.of(
                "EFECTIVO",
                "TRANSFERENCIA",
                "SINPE_MOVIL",
                "TARJETA")
                .contains(metodoPago)) {

            throw new IllegalArgumentException(
                    "El método de pago no es válido.");
        }

        Vehiculo vehiculo = entityManager.find(
                Vehiculo.class,
                vehiculoId,
                LockModeType.PESSIMISTIC_WRITE);

        if (vehiculo == null) {

            throw new IllegalArgumentException(
                    "El vehículo seleccionado no existe.");
        }

        if (!Boolean.TRUE.equals(vehiculo.getActivo())) {

            throw new IllegalArgumentException(
                    "El vehículo se encuentra inactivo.");
        }

        if (Boolean.TRUE.equals(vehiculo.getPremium())) {

            throw new IllegalArgumentException(
                    "El vehículo ya cuenta con una publicación premium.");
        }

        Transaccion transaccion = new Transaccion();

        transaccion.setMonto(monto);
        transaccion.setMetodoPago(metodoPago);
        transaccion.setEstado("COMPLETADA");
        transaccion.setTipoServicio("PUBLICACION_PREMIUM");
        transaccion.setVehiculo(vehiculo);
        transaccion.setRegistradoPor(usuario);

        vehiculo.setPremium(true);

        return transaccionRepository.saveAndFlush(transaccion);
    }
}
