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
    private final MensajeService mensajeService;

    public TransaccionService(
            TransaccionRepository transaccionRepository,
            UsuarioRepository usuarioRepository,
            EntityManager entityManager,
            MensajeService mensajeService) {

        this.transaccionRepository = transaccionRepository;
        this.usuarioRepository = usuarioRepository;
        this.entityManager = entityManager;
        this.mensajeService = mensajeService;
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
                        mensajeService.obtener(
                                "error.authenticatedUserNotFound")));

        if (!Boolean.TRUE.equals(usuario.getActivo())
                || !List.of("ADMINISTRADOR", "COLABORADOR")
                        .contains(usuario.getRol().getNombre())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.transactionPermission"));
        }

        if (monto == null
                || !Double.isFinite(monto)
                || monto <= 0) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.invalidAmount"));
        }

        if (metodoPago == null) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.selectPayment"));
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
                    mensajeService.obtener(
                            "error.invalidPayment"));
        }

        Vehiculo vehiculo = entityManager.find(
                Vehiculo.class,
                vehiculoId,
                LockModeType.PESSIMISTIC_WRITE);

        if (vehiculo == null) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleNotFound"));
        }

        if (!Boolean.TRUE.equals(vehiculo.getActivo())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleInactive"));
        }

        if (Boolean.TRUE.equals(vehiculo.getPremium())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleAlreadyPremium"));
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