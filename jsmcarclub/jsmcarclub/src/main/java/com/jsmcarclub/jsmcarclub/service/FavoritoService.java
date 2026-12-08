package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Favorito;
import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.repository.FavoritoRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final MensajeService mensajeService;

    public FavoritoService(
            FavoritoRepository favoritoRepository,
            MensajeService mensajeService) {

        this.favoritoRepository = favoritoRepository;
        this.mensajeService = mensajeService;
    }

    public List<Favorito> listarPorUsuario(Long usuarioId) {

        return favoritoRepository.findByUsuarioId(usuarioId);
    }

    public Favorito guardar(Favorito favorito) {

        return favoritoRepository.save(favorito);
    }

    @Transactional
    public void eliminar(
            Long usuarioId,
            Long vehiculoId) {

        favoritoRepository.deleteByUsuarioIdAndVehiculoId(
                usuarioId,
                vehiculoId);
    }

    public boolean esFavorito(
            Long usuarioId,
            Long vehiculoId) {

        return favoritoRepository
                .findByUsuarioIdAndVehiculoId(
                        usuarioId,
                        vehiculoId)
                .isPresent();
    }

    @Transactional
    public Favorito agregarFavorito(
            Usuario usuario,
            Vehiculo vehiculo) {

        if (usuario == null ||
                !Boolean.TRUE.equals(usuario.getActivo())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.favoriteUserUnavailable"));
        }

        if (vehiculo == null ||
                !Boolean.TRUE.equals(vehiculo.getActivo())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.favoriteVehicleUnavailable"));
        }

        if (esFavorito(usuario.getId(), vehiculo.getId())) {

            throw new IllegalArgumentException(
                    mensajeService.obtener(
                            "error.favoriteExists"));
        }

        Favorito favorito = new Favorito();

        favorito.setUsuario(usuario);
        favorito.setVehiculo(vehiculo);

        return favoritoRepository.saveAndFlush(favorito);
    }
}