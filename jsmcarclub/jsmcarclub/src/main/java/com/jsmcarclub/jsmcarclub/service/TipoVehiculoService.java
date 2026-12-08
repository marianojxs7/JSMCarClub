
package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.TipoVehiculo;
import com.jsmcarclub.jsmcarclub.repository.TipoVehiculoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TipoVehiculoService {

    private final TipoVehiculoRepository tipoRepository;

    public TipoVehiculoService(TipoVehiculoRepository tipoRepository) {
        this.tipoRepository = tipoRepository;
    }

    public List<TipoVehiculo> listar() {
        return tipoRepository.findAll();
    }

    public TipoVehiculo buscarPorId(Long id) {
        return tipoRepository.findById(id).orElse(null);
    }

    public TipoVehiculo guardar(TipoVehiculo tipo) {
        return tipoRepository.save(tipo);
    }

    public void eliminar(Long id) {
        tipoRepository.deleteById(id);
    }

    @Transactional
    public TipoVehiculo guardarValidado(Long id, String nombre) {

        nombre = nombre.trim();

        if (nombre.isEmpty() || nombre.length() > 60) {

            throw new IllegalArgumentException(
                    "Ingrese un nombre de tipo de vehículo válido.");
        }

        TipoVehiculo tipo;

        if (id == null) {

            tipo = new TipoVehiculo();

        } else {

            tipo = buscarPorId(id);

            if (tipo == null) {

                throw new IllegalArgumentException(
                        "El tipo de vehículo seleccionado no existe.");
            }
        }

        for (TipoVehiculo existente : tipoRepository.findAll()) {

            if (existente.getNombre().equalsIgnoreCase(nombre)
                    && !existente.getId().equals(id)) {

                throw new IllegalArgumentException(
                        "Ya existe un tipo de vehículo con ese nombre.");
            }
        }

        tipo.setNombre(nombre);

        return tipoRepository.saveAndFlush(tipo);
    }

    @Transactional
    public void eliminarValidado(Long id) {

        if (!tipoRepository.existsById(id)) {

            throw new IllegalArgumentException(
                    "El tipo de vehículo seleccionado no existe.");
        }

        tipoRepository.deleteById(id);
        tipoRepository.flush();
    }
}
