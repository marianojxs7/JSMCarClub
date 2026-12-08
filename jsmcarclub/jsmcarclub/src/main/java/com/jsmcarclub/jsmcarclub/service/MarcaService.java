
package com.jsmcarclub.jsmcarclub.service;

import com.jsmcarclub.jsmcarclub.domain.Marca;
import com.jsmcarclub.jsmcarclub.repository.MarcaRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MarcaService {

    private final MarcaRepository marcaRepository;

    public MarcaService(MarcaRepository marcaRepository) {
        this.marcaRepository = marcaRepository;
    }

    public List<Marca> listar() {
        return marcaRepository.findAll();
    }

    public Marca buscarPorId(Long id) {
        return marcaRepository.findById(id).orElse(null);
    }

    public Marca guardar(Marca marca) {
        return marcaRepository.save(marca);
    }

    public void eliminar(Long id) {
        marcaRepository.deleteById(id);
    }

    @Transactional
    public Marca guardarValidada(Long id, String nombre) {

        nombre = nombre.trim();

        if (nombre.isEmpty() || nombre.length() > 60) {

            throw new IllegalArgumentException(
                    "Ingrese un nombre de marca válido.");
        }

        Marca marca;

        if (id == null) {

            marca = new Marca();

        } else {

            marca = buscarPorId(id);

            if (marca == null) {

                throw new IllegalArgumentException(
                        "La marca seleccionada no existe.");
            }
        }

        for (Marca existente : marcaRepository.findAll()) {

            if (existente.getNombre().equalsIgnoreCase(nombre)
                    && !existente.getId().equals(id)) {

                throw new IllegalArgumentException(
                        "Ya existe una marca con ese nombre.");
            }
        }

        marca.setNombre(nombre);

        return marcaRepository.saveAndFlush(marca);
    }

    @Transactional
    public void eliminarValidada(Long id) {

        if (!marcaRepository.existsById(id)) {

            throw new IllegalArgumentException(
                    "La marca seleccionada no existe.");
        }

        marcaRepository.deleteById(id);
        marcaRepository.flush();
    }
}
