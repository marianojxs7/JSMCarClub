package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.domain.Usuario;

import com.jsmcarclub.jsmcarclub.repository.VehiculoRepository;
import com.jsmcarclub.jsmcarclub.repository.FavoritoRepository;
import com.jsmcarclub.jsmcarclub.repository.FotografiaRepository;
import com.jsmcarclub.jsmcarclub.repository.TransaccionRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.time.Year;

@Service
public class VehiculoService {

    private final VehiculoRepository vehiculoRepository;
    private final FavoritoRepository favoritoRepository;
    private final FotografiaRepository fotografiaRepository;
    private final TransaccionRepository transaccionRepository;
    private final MensajeService mensajeService;
    private final EntityManager entityManager;

    public VehiculoService(
            VehiculoRepository vehiculoRepository,
            FavoritoRepository favoritoRepository,
            FotografiaRepository fotografiaRepository,
            TransaccionRepository transaccionRepository,
            MensajeService mensajeService,
            EntityManager entityManager) {

        this.vehiculoRepository = vehiculoRepository;
        this.favoritoRepository = favoritoRepository;
        this.fotografiaRepository = fotografiaRepository;
        this.transaccionRepository = transaccionRepository;
        this.mensajeService = mensajeService;
        this.entityManager = entityManager;
    }

    public List<Vehiculo> listar() {

        return vehiculoRepository.findAll();
    }

    public List<Vehiculo> listarActivos() {

        return vehiculoRepository.findByActivoTrue();
    }

    public List<Vehiculo> listarPremium() {

        return vehiculoRepository
                .findByPremiumTrueAndActivoTrue();
    }

    public Vehiculo buscarPorId(Long id) {

        return vehiculoRepository
                .findById(id)
                .orElse(null);
    }

    public Vehiculo guardar(Vehiculo vehiculo) {

        return vehiculoRepository.save(vehiculo);
    }

    public List<Vehiculo> filtrarPorMarca(Long marcaId) {

        return vehiculoRepository
                .findByMarcaIdAndActivoTrue(marcaId);
    }

    public List<Vehiculo> filtrarPorTipo(Long tipoId) {

        return vehiculoRepository
                .findByTipoVehiculoIdAndActivoTrue(tipoId);
    }

    public List<Vehiculo> filtrarPorPrecio(
            Double minimo,
            Double maximo) {

        return vehiculoRepository
                .findByPrecioBetweenAndActivoTrue(
                        minimo,
                        maximo);
    }

    @Transactional
    public Vehiculo guardarValidado(Vehiculo datos) {

        validarVehiculo(datos);

        Vehiculo vehiculo;

        if (datos.getId() == null) {

            vehiculo = new Vehiculo();

            vehiculo.setPremium(false);
            vehiculo.setActivo(true);

            vehiculo.setRegistradoPor(
                    datos.getRegistradoPor());

        } else {

            vehiculo = entityManager.find(
                    Vehiculo.class,
                    datos.getId(),
                    LockModeType.PESSIMISTIC_WRITE);

            if (vehiculo == null) {

                throw new IllegalArgumentException(
                        mensajeService.obtener(
                                "error.vehicleNotFound"));
            }
        }

        String placa = datos.getPlaca()
                .trim()
                .toUpperCase(Locale.ROOT);

        for (Vehiculo existente :
                vehiculoRepository.findAll()) {

            if (existente.getPlaca()
                    .equalsIgnoreCase(placa)
                    && !existente.getId()
                            .equals(datos.getId())) {

                throw new IllegalArgumentException(
                        mensajeService.obtener(
                                "error.vehiclePlateExists"));
            }
        }

        vehiculo.setPlaca(placa);

        vehiculo.setMarca(datos.getMarca());

        vehiculo.setModelo(
                datos.getModelo().trim());

        vehiculo.setAnio(datos.getAnio());

        vehiculo.setTipoVehiculo(
                datos.getTipoVehiculo());

        vehiculo.setKilometraje(
                datos.getKilometraje());

        vehiculo.setPrecio(datos.getPrecio());

        vehiculo.setCombustible(
                datos.getCombustible());

        vehiculo.setTransmision(
                datos.getTransmision());

        vehiculo.setDescripcion(
                datos.getDescripcion() == null
                        ? ""
                        : datos.getDescripcion().trim());

        vehiculo.setEstado(datos.getEstado());

        vehiculo.setNombrePropietario(
                datos.getNombrePropietario().trim());

        vehiculo.setTelefonoPropietario(
                datos.getTelefonoPropietario().trim());

        return vehiculoRepository.saveAndFlush(vehiculo);
    }

    private void validarVehiculo(Vehiculo vehiculo) {

        if (vehiculo.getPlaca() == null
                || vehiculo.getPlaca().isBlank()
                || vehiculo.getPlaca().trim().length() > 20) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehiclePlate"));
        }

        if (vehiculo.getModelo() == null
                || vehiculo.getModelo().isBlank()
                || vehiculo.getModelo().trim().length() > 100) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleModel"));
        }

        if (vehiculo.getAnio() == null
                || vehiculo.getAnio() < 1900
                || vehiculo.getAnio() >
                        Year.now().getValue() + 1) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleYear"));
        }

        if (vehiculo.getKilometraje() == null
                || vehiculo.getKilometraje() < 0) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleMileage"));
        }

        if (vehiculo.getPrecio() == null
                || !Double.isFinite(vehiculo.getPrecio())
                || vehiculo.getPrecio() < 0) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehiclePrice"));
        }

        if (vehiculo.getMarca() == null
                || vehiculo.getTipoVehiculo() == null
                || vehiculo.getCombustible() == null
                || vehiculo.getTransmision() == null) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleCatalog"));
        }

        if (vehiculo.getDescripcion() != null
                && vehiculo.getDescripcion().length() > 1000) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleDescription"));
        }

        if (vehiculo.getEstado() == null
                || !List.of(
                        "DISPONIBLE",
                        "RESERVADO",
                        "VENDIDO")
                        .contains(vehiculo.getEstado())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleStatus"));
        }

        if (vehiculo.getNombrePropietario() == null
                || vehiculo.getNombrePropietario().isBlank()
                || vehiculo.getNombrePropietario()
                        .trim().length() > 100) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleOwner"));
        }

        if (vehiculo.getTelefonoPropietario() == null
                || vehiculo.getTelefonoPropietario().isBlank()
                || vehiculo.getTelefonoPropietario()
                        .trim().length() > 20) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleOwnerPhone"));
        }

        Usuario usuario = vehiculo.getRegistradoPor();

        if (usuario == null
                || !Boolean.TRUE.equals(usuario.getActivo())
                || usuario.getRol() == null
                || !List.of(
                        "ADMINISTRADOR",
                        "COLABORADOR")
                        .contains(usuario.getRol().getNombre())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleRegisteredBy"));
        }
    }

    @Transactional
    public boolean eliminarValidado(Long id) {

        Vehiculo vehiculo = entityManager.find(
                Vehiculo.class,
                id,
                LockModeType.PESSIMISTIC_WRITE);

        if (vehiculo == null) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.vehicleNotFound"));
        }

        if (transaccionRepository.existsByVehiculoId(id)) {

            vehiculo.setActivo(false);

            vehiculoRepository.saveAndFlush(vehiculo);

            return false;
        }

        favoritoRepository.deleteByVehiculoId(id);
        favoritoRepository.flush();

        fotografiaRepository.deleteByVehiculoId(id);
        fotografiaRepository.flush();

        vehiculoRepository.delete(vehiculo);
        vehiculoRepository.flush();

        return true;
    }

    @Transactional
    public void eliminar(Long id) {

        eliminarValidado(id);
    }
}