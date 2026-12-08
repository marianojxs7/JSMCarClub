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
    private final MensajeService mensajeService;

    public FotografiaService(
            FotografiaRepository fotografiaRepository,
            MensajeService mensajeService) {

        this.fotografiaRepository = fotografiaRepository;
        this.mensajeService = mensajeService;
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
                    mensajeService.obtener(
                            "error.vehicleNotFound"));
        }

        url = url.trim();
        descripcion = descripcion.trim();

        if (url.isEmpty() || url.length() > 500) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.photoURLLength"));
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
                    mensajeService.obtener(
                            "error.photoURL"));
        }

        if (descripcion.length() > 150) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.photoDescription"));
        }

        if (orden == null || orden < 1) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.photoOrder"));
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
                        mensajeService.obtener(
                                "error.photoOwnership"));
            }
        }

        for (Fotografia existente :
                listarPorVehiculo(vehiculo.getId())) {

            if (!existente.getId().equals(id)) {

                if (existente.getUrl().equals(url)) {

                    throw new IllegalArgumentException(
                            mensajeService.obtener(
                                    "error.photoExists"));
                }

                if (existente.getOrden().equals(orden)) {

                    throw new IllegalArgumentException(
                            mensajeService.obtener(
                                    "error.photoOrderExists"));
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
    public void eliminarValidada(
            Long id,
            Long vehiculoId) {

        Fotografia fotografia = buscarPorId(id);

        if (fotografia == null
                || !fotografia.getVehiculo().getId()
                        .equals(vehiculoId)) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.photoOwnership"));
        }

        fotografiaRepository.deleteById(id);
        fotografiaRepository.flush();
    }
}