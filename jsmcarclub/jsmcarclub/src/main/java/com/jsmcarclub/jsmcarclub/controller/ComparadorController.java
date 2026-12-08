package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.domain.Fotografia;
import com.jsmcarclub.jsmcarclub.service.ComparadorService;
import com.jsmcarclub.jsmcarclub.service.FotografiaService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ComparadorController {

    private final ComparadorService comparadorService;
    private final FotografiaService fotografiaService;

    public ComparadorController(
            ComparadorService comparadorService,
            FotografiaService fotografiaService) {

        this.comparadorService = comparadorService;
        this.fotografiaService = fotografiaService;
    }

    @GetMapping("/comparador")
    public String comparar(
            @RequestParam(
                    name = "ids",
                    required = false)
                    List<Long> ids,
            Model model) {

        try {

            List<Vehiculo> vehiculos =
                    comparadorService.comparar(ids);

            Map<Long, String> portadas = new HashMap<>();

            for (Vehiculo vehiculo : vehiculos) {

                List<Fotografia> fotografias =
                        fotografiaService.listarPorVehiculo(
                                vehiculo.getId());

                if (!fotografias.isEmpty()) {

                    portadas.put(
                            vehiculo.getId(),
                            fotografias.get(0).getUrl());
                }
            }

            model.addAttribute("vehiculos", vehiculos);
            model.addAttribute("portadas", portadas);

            model.addAttribute(
                    "precioMinimo",
                    comparadorService.obtenerPrecioMinimo(
                            vehiculos));

            model.addAttribute(
                    "menorKilometraje",
                    comparadorService.obtenerMenorKilometraje(
                            vehiculos));

            model.addAttribute(
                    "anioMasReciente",
                    comparadorService.obtenerAnioMasReciente(
                            vehiculos));

            model.addAttribute(
                    "diferenciaPrecio",
                    comparadorService.obtenerDiferenciaPrecio(
                            vehiculos));

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
        }

        return "catalogo/comparador";
    }
}