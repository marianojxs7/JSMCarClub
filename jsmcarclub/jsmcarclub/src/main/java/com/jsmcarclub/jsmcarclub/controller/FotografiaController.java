package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Fotografia;
import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.service.FotografiaService;
import com.jsmcarclub.jsmcarclub.service.VehiculoService;
import com.jsmcarclub.jsmcarclub.service.MensajeService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/fotografias")
public class FotografiaController {

    private final FotografiaService fotografiaService;
    private final VehiculoService vehiculoService;
    private final MensajeService mensajeService;

    public FotografiaController(
            FotografiaService fotografiaService,
            VehiculoService vehiculoService,
            MensajeService mensajeService) {

        this.fotografiaService = fotografiaService;
        this.vehiculoService = vehiculoService;
        this.mensajeService = mensajeService;
    }

    @GetMapping("/{vehiculoId}")
    public String listar(
            @PathVariable Long vehiculoId,
            Model model) {

        Vehiculo vehiculo =
                vehiculoService.buscarPorId(vehiculoId);

        if (vehiculo == null) {

            return "redirect:/admin/vehiculos";
        }

        model.addAttribute("vehiculo", vehiculo);

        model.addAttribute("fotografias",
                fotografiaService.listarPorVehiculo(vehiculoId));

        return "admin/fotografias/listado";
    }

    @GetMapping("/nuevo/{vehiculoId}")
    public String nuevo(
            @PathVariable Long vehiculoId,
            Model model) {

        Vehiculo vehiculo =
                vehiculoService.buscarPorId(vehiculoId);

        if (vehiculo == null) {

            return "redirect:/admin/vehiculos";
        }

        Fotografia fotografia = new Fotografia();

        fotografia.setVehiculo(vehiculo);

        int siguienteOrden = fotografiaService
                .listarPorVehiculo(vehiculoId)
                .stream()
                .mapToInt(Fotografia::getOrden)
                .max()
                .orElse(0) + 1;

        fotografia.setOrden(siguienteOrden);

        model.addAttribute("vehiculo", vehiculo);
        model.addAttribute("fotografia", fotografia);

        return "admin/fotografias/formulario";
    }

    @GetMapping("/editar/{vehiculoId}/{id}")
    public String editar(
            @PathVariable Long vehiculoId,
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Vehiculo vehiculo =
                vehiculoService.buscarPorId(vehiculoId);

        if (vehiculo == null) {

            return "redirect:/admin/vehiculos";
        }

        Fotografia fotografia =
                fotografiaService.buscarPorId(id);

        if (fotografia == null
                || !fotografia.getVehiculo().getId()
                        .equals(vehiculoId)) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener("error.photoNotFound"));

            return "redirect:/admin/fotografias/" + vehiculoId;
        }

        model.addAttribute("vehiculo", vehiculo);
        model.addAttribute("fotografia", fotografia);

        return "admin/fotografias/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam(required = false) Long id,
            @RequestParam Long vehiculoId,
            @RequestParam String url,
            @RequestParam(defaultValue = "") String descripcion,
            @RequestParam Integer orden,
            Model model,
            RedirectAttributes redirectAttributes) {

        Vehiculo vehiculo =
                vehiculoService.buscarPorId(vehiculoId);

        if (vehiculo == null) {

            return "redirect:/admin/vehiculos";
        }

        try {

            fotografiaService.guardarValidada(
                    id,
                    vehiculo,
                    url,
                    descripcion,
                    orden);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.photoSaved"));

            return "redirect:/admin/fotografias/" + vehiculoId;

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            Fotografia fotografia = new Fotografia();

            fotografia.setId(id);
            fotografia.setVehiculo(vehiculo);
            fotografia.setUrl(url);
            fotografia.setDescripcion(descripcion);
            fotografia.setOrden(orden);

            model.addAttribute("vehiculo", vehiculo);
            model.addAttribute("fotografia", fotografia);

            return "admin/fotografias/formulario";
        }
    }

    @PostMapping("/eliminar/{vehiculoId}/{id}")
    public String eliminar(
            @PathVariable Long vehiculoId,
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            fotografiaService.eliminarValidada(
                    id, vehiculoId);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener("success.photoDeleted"));

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/admin/fotografias/" + vehiculoId;
    }
}