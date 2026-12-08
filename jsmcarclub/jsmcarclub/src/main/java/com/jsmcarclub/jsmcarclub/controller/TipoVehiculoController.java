
package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.TipoVehiculo;
import com.jsmcarclub.jsmcarclub.service.TipoVehiculoService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tipos")
public class TipoVehiculoController {

    private final TipoVehiculoService tipoVehiculoService;

    public TipoVehiculoController(
            TipoVehiculoService tipoVehiculoService) {

        this.tipoVehiculoService = tipoVehiculoService;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("tipos",
                tipoVehiculoService.listar());

        return "admin/tipos/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("tipo", new TipoVehiculo());

        return "admin/tipos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(required = false) Long id,
            @RequestParam String nombre,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            tipoVehiculoService.guardarValidado(id, nombre);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Tipo de vehículo guardado correctamente.");

            return "redirect:/admin/tipos";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    "No fue posible guardar el tipo de vehículo. "
                    + "Compruebe que el nombre no esté registrado.");
        }

        TipoVehiculo tipo = new TipoVehiculo();

        tipo.setId(id);
        tipo.setNombre(nombre);

        model.addAttribute("tipo", tipo);

        return "admin/tipos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        TipoVehiculo tipo =
                tipoVehiculoService.buscarPorId(id);

        if (tipo == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "El tipo de vehículo seleccionado no existe.");

            return "redirect:/admin/tipos";
        }

        model.addAttribute("tipo", tipo);

        return "admin/tipos/formulario";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            tipoVehiculoService.eliminarValidado(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Tipo de vehículo eliminado correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se puede eliminar este tipo porque "
                    + "está asociado a vehículos registrados.");
        }

        return "redirect:/admin/tipos";
    }
}
