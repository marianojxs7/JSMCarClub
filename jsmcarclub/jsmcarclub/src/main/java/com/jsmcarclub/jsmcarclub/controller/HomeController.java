
package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.domain.Fotografia;
import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.service.VehiculoService;
import com.jsmcarclub.jsmcarclub.service.MarcaService;
import com.jsmcarclub.jsmcarclub.service.TipoVehiculoService;
import com.jsmcarclub.jsmcarclub.service.FotografiaService;
import com.jsmcarclub.jsmcarclub.service.FavoritoService;
import com.jsmcarclub.jsmcarclub.service.UsuarioService;
import com.jsmcarclub.jsmcarclub.service.CombustibleService;
import com.jsmcarclub.jsmcarclub.service.TransmisionService;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Comparator;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class HomeController {

    private final VehiculoService vehiculoService;
    private final MarcaService marcaService;
    private final TipoVehiculoService tipoVehiculoService;
    private final FotografiaService fotografiaService;
    private final FavoritoService favoritoService;
    private final UsuarioService usuarioService;
    private final CombustibleService combustibleService;
    private final TransmisionService transmisionService;

    public HomeController(
            VehiculoService vehiculoService,
            MarcaService marcaService,
            TipoVehiculoService tipoVehiculoService,
            FotografiaService fotografiaService,
            FavoritoService favoritoService,
            UsuarioService usuarioService,
            CombustibleService combustibleService,
            TransmisionService transmisionService) {

        this.vehiculoService = vehiculoService;
        this.marcaService = marcaService;
        this.tipoVehiculoService = tipoVehiculoService;
        this.fotografiaService = fotografiaService;
        this.favoritoService = favoritoService;
        this.usuarioService = usuarioService;
        this.combustibleService = combustibleService;
        this.transmisionService = transmisionService;
    }

    @GetMapping("/")
    public String inicio(Model model) {

        model.addAttribute("vehiculos",
                vehiculoService.listarActivos());

        model.addAttribute("vehiculosPremium",
                vehiculoService.listarPremium());

        return "index";
    }

    @GetMapping("/catalogo")
    public String catalogo(
            @RequestParam(required = false) String buscar,
            @RequestParam(required = false) Long marcaId,
            @RequestParam(required = false) Long tipoId,
            @RequestParam(required = false) Double precioMin,
            @RequestParam(required = false) Double precioMax,
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Long combustibleId,
            @RequestParam(required = false) Long transmisionId,
            Model model) {

        List<Vehiculo> vehiculos =
                vehiculoService.listarActivos();

        List<Integer> anios = vehiculos.stream()
                .map(Vehiculo::getAnio)
                .filter(Objects::nonNull)
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        // FILTRO POR MARCA O MODELO

        if (buscar != null && !buscar.isBlank()) {

            String texto = buscar.toLowerCase().trim();

            vehiculos = vehiculos.stream()
                    .filter(v ->
                            (v.getModelo() != null &&
                             v.getModelo().toLowerCase().contains(texto))
                            ||
                            (v.getMarca() != null &&
                             v.getMarca().getNombre()
                                     .toLowerCase().contains(texto)))
                    .collect(Collectors.toList());
        }

        // FILTRO POR MARCA

        if (marcaId != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getMarca() != null
                            && v.getMarca().getId().equals(marcaId))
                    .collect(Collectors.toList());
        }

        // FILTRO POR TIPO

        if (tipoId != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getTipoVehiculo() != null
                            && v.getTipoVehiculo()
                                    .getId().equals(tipoId))
                    .collect(Collectors.toList());
        }

        // FILTRO POR PRECIO MINIMO

        if (precioMin != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getPrecio() != null
                            && v.getPrecio() >= precioMin)
                    .collect(Collectors.toList());
        }

        // FILTRO POR PRECIO MAXIMO

        if (precioMax != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getPrecio() != null
                            && v.getPrecio() <= precioMax)
                    .collect(Collectors.toList());
        }

        // FILTRO POR AÑO

        if (anio != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getAnio() != null
                            && v.getAnio().equals(anio))
                    .collect(Collectors.toList());
        }

        // FILTRO POR COMBUSTIBLE

        if (combustibleId != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getCombustible() != null
                            && v.getCombustible()
                                    .getId().equals(combustibleId))
                    .collect(Collectors.toList());
        }

        // FILTRO POR TRANSMISION

        if (transmisionId != null) {

            vehiculos = vehiculos.stream()
                    .filter(v -> v.getTransmision() != null
                            && v.getTransmision()
                                    .getId().equals(transmisionId))
                    .collect(Collectors.toList());
        }

        // FOTOGRAFIAS DE PORTADA

        Map<Long, String> portadas = new HashMap<>();

        for (Vehiculo vehiculo : vehiculos) {

            List<Fotografia> fotos =
                    fotografiaService.listarPorVehiculo(
                            vehiculo.getId());

            if (!fotos.isEmpty()) {

                portadas.put(
                        vehiculo.getId(),
                        fotos.get(0).getUrl());
            }
        }

        // DATOS DEL CATALOGO

        model.addAttribute("vehiculos", vehiculos);
        model.addAttribute("portadas", portadas);

        model.addAttribute("marcas",
                marcaService.listar());

        model.addAttribute("tipos",
                tipoVehiculoService.listar());

        model.addAttribute("combustibles",
                combustibleService.listar());

        model.addAttribute("transmisiones",
                transmisionService.listar());

        model.addAttribute("anios", anios);

        // CONSERVAR LOS FILTROS SELECCIONADOS

        model.addAttribute("buscar", buscar);
        model.addAttribute("marcaId", marcaId);
        model.addAttribute("tipoId", tipoId);
        model.addAttribute("precioMin", precioMin);
        model.addAttribute("precioMax", precioMax);
        model.addAttribute("anio", anio);
        model.addAttribute("combustibleId", combustibleId);
        model.addAttribute("transmisionId", transmisionId);

        return "catalogo/listado";
    }

    @GetMapping("/vehiculo/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model,
            Principal principal) {

        Vehiculo vehiculo =
                vehiculoService.buscarPorId(id);

        if (vehiculo == null ||
                !Boolean.TRUE.equals(vehiculo.getActivo())) {

            return "redirect:/catalogo";
        }

        model.addAttribute("vehiculo", vehiculo);

        model.addAttribute("fotografias",
                fotografiaService.listarPorVehiculo(id));

        boolean esFavorito = false;

        if (principal != null) {

            Usuario usuario = usuarioService
                    .buscarPorCorreo(principal.getName());

            if (usuario != null &&
                    Boolean.TRUE.equals(usuario.getActivo())) {

                esFavorito = favoritoService.esFavorito(
                        usuario.getId(),
                        id);
            }
        }

        model.addAttribute("esFavorito", esFavorito);

        return "catalogo/detalle";
    }
}
