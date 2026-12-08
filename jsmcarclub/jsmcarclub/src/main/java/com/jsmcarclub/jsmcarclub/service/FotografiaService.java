
package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Fotografia;
import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.repository.FotografiaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;

@Service
public class FotografiaService {

    private final FotografiaRepository fotografiaRepository;

    public FotografiaService(
            FotografiaRepository fotografiaRepository) {

        this.fotografiaRepository = fotografiaRepository;
    }

    public List<Fotografia> listar() {
        return fotografiaRepository.findAll();
    }

    public List<Fotografia> listarPorVehiculo(Long vehiculoId) {
        return fotografiaRepository
                .findByVehiculoIdOrderByOrdenAsc(vehiculoId);
    }

    public Fotografia guardar(Fotografia fotografia) {
        return fotografiaRepository.save(fotografia);
    }

    public void eliminar(Long id) {
        fotografiaRepository.deleteById(id);
    }

    public Fotografia buscarPorId(Long id) {
        return fotografiaRepository.findById(id).orElse(null);
    }

    @Transactional
    public Fotografia guardarValidada(
            Long id,
            Vehiculo vehiculo,
            String url,
            String descripcion,
            Integer orden) {

        if (vehiculo == null) {

            throw new IllegalArgumentException(
                    "El vehículo seleccionado no existe.");
        }

        url = url.trim();
        descripcion = descripcion.trim();

        if (url.isEmpty() || url.length() > 500) {

            throw new IllegalArgumentException(
                    "Ingrese una URL válida de hasta 500 caracteres.");
        }

        try {

            URI uri = URI.create(url);

            if (uri.getHost() == null
                    || uri.getUserInfo() != null
                    || (!"https".equalsIgnoreCase(uri.getScheme())
                    && !"http".equalsIgnoreCase(uri.getScheme()))) {

                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "La fotografía debe tener una URL HTTP o HTTPS válida.");
        }

        if (descripcion.length() > 150) {

            throw new IllegalArgumentException(
                    "La descripción no puede superar los 150 caracteres.");
        }

        if (orden == null || orden < 1) {

            throw new IllegalArgumentException(
                    "El orden debe ser mayor o igual a 1.");
        }

        Fotografia fotografia;

        if (id == null) {

            fotografia = new Fotografia();

        } else {

            fotografia = buscarPorId(id);

            if (fotografia == null
                    || !fotografia.getVehiculo().getId()
                            .equals(vehiculo.getId())) {

                throw new IllegalArgumentException(
                        "La fotografía no pertenece a este vehículo.");
            }
        }

        for (Fotografia existente :
                listarPorVehiculo(vehiculo.getId())) {

            if (!existente.getId().equals(id)) {

                if (existente.getUrl().equals(url)) {

                    throw new IllegalArgumentException(
                            "Esta fotografía ya está registrada.");
                }

                if (existente.getOrden().equals(orden)) {

                    throw new IllegalArgumentException(
                            "Ya existe una fotografía con ese orden.");
                }
            }
        }

        fotografia.setVehiculo(vehiculo);
        fotografia.setUrl(url);
        fotografia.setDescripcion(descripcion);
        fotografia.setOrden(orden);

        return fotografiaRepository.saveAndFlush(fotografia);
    }

    @Transactional
    public void eliminarValidada(Long id, Long vehiculoId) {

        Fotografia fotografia = buscarPorId(id);

        if (fotografia == null
                || !fotografia.getVehiculo().getId()
                        .equals(vehiculoId)) {

            throw new IllegalArgumentException(
                    "La fotografía no pertenece a este vehículo.");
        }

        fotografiaRepository.deleteById(id);
        fotografiaRepository.flush();
    }
}
