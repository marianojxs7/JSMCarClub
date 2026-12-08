package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Vehiculo;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ComparadorService {

    private final VehiculoService vehiculoService;
    private final MensajeService mensajeService;

    public ComparadorService(
            VehiculoService vehiculoService,
            MensajeService mensajeService) {

        this.vehiculoService = vehiculoService;
        this.mensajeService = mensajeService;
    }

    @Transactional(readOnly = true)
    public List<Vehiculo> comparar(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("compare.minimum"));
        }

        Set<Long> idsUnicos = new LinkedHashSet<>(ids);

        if (idsUnicos.size() < 2) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("compare.minimum"));
        }

        if (idsUnicos.size() > 3) {

            throw new IllegalArgumentException(
                    mensajeService.obtener("compare.maximum"));
        }

        List<Vehiculo> vehiculos = new ArrayList<>();

        for (Long id : idsUnicos) {

            if (id == null || id <= 0) {

                throw new IllegalArgumentException(
                        mensajeService.obtener("compare.invalid"));
            }

            Vehiculo vehiculo = vehiculoService.buscarPorId(id);

            if (vehiculo == null ||
                    !Boolean.TRUE.equals(vehiculo.getActivo())) {

                throw new IllegalArgumentException(
                        mensajeService.obtener("compare.invalid"));
            }

            vehiculos.add(vehiculo);
        }

        return vehiculos;
    }

    public double obtenerPrecioMinimo(List<Vehiculo> vehiculos) {

        return vehiculos.stream()
                .mapToDouble(Vehiculo::getPrecio)
                .min()
                .orElse(0);
    }

    public double obtenerPrecioMaximo(List<Vehiculo> vehiculos) {

        return vehiculos.stream()
                .mapToDouble(Vehiculo::getPrecio)
                .max()
                .orElse(0);
    }

    public int obtenerMenorKilometraje(List<Vehiculo> vehiculos) {

        return vehiculos.stream()
                .mapToInt(Vehiculo::getKilometraje)
                .min()
                .orElse(0);
    }

    public int obtenerAnioMasReciente(List<Vehiculo> vehiculos) {

        return vehiculos.stream()
                .mapToInt(Vehiculo::getAnio)
                .max()
                .orElse(0);
    }

    public double obtenerDiferenciaPrecio(
            List<Vehiculo> vehiculos) {

        return obtenerPrecioMaximo(vehiculos)
                - obtenerPrecioMinimo(vehiculos);
    }
}