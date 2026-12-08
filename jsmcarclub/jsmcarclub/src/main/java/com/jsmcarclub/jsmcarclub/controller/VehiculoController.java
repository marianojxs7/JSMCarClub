package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Usuario;
import com.jsmcarclub.jsmcarclub.domain.Vehiculo;

import com.jsmcarclub.jsmcarclub.service.VehiculoService;
import com.jsmcarclub.jsmcarclub.service.MarcaService;
import com.jsmcarclub.jsmcarclub.service.TipoVehiculoService;
import com.jsmcarclub.jsmcarclub.service.CombustibleService;
import com.jsmcarclub.jsmcarclub.service.TransmisionService;
import com.jsmcarclub.jsmcarclub.service.UsuarioService;
import com.jsmcarclub.jsmcarclub.service.MensajeService;

import java.security.Principal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;
    private final MarcaService marcaService;
    private final TipoVehiculoService tipoVehiculoService;
    private final CombustibleService combustibleService;
    private final TransmisionService transmisionService;
    private final UsuarioService usuarioService;
    private final MensajeService mensajeService;

    public VehiculoController(
            VehiculoService vehiculoService,
            MarcaService marcaService,
            TipoVehiculoService tipoVehiculoService,
            CombustibleService combustibleService,
            TransmisionService transmisionService,
            UsuarioService usuarioService,
            MensajeService mensajeService) {

        this.vehiculoService = vehiculoService;
        this.marcaService = marcaService;
        this.tipoVehiculoService = tipoVehiculoService;
        this.combustibleService = combustibleService;
        this.transmisionService = transmisionService;
        this.usuarioService = usuarioService;
        this.mensajeService = mensajeService;
    }

    @InitBinder("vehiculo")
    public void configurarBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "id",
                "placa",
                "modelo",
                "anio",
                "kilometraje",
                "precio",
                "descripcion",
                "estado",
                "nombrePropietario",
                "telefonoPropietario");
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "vehiculos",
                vehiculoService.listar());

        return "admin/vehiculos/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(
            Model model,
            Principal principal) {

        Vehiculo vehiculo = new Vehiculo();

        Usuario usuario = usuarioService
                .buscarPorCorreo(principal.getName());

        vehiculo.setRegistradoPor(usuario);

        model.addAttribute("vehiculo", vehiculo);

        cargarCatalogos(model);

        return "admin/vehiculos/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute("vehiculo") Vehiculo vehiculo,
            @RequestParam Long marcaId,
            @RequestParam Long tipoVehiculoId,
            @RequestParam Long combustibleId,
            @RequestParam Long transmisionId,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            vehiculo.setMarca(
                    marcaService.buscarPorId(marcaId));

            vehiculo.setTipoVehiculo(
                    tipoVehiculoService
                            .buscarPorId(tipoVehiculoId));

            vehiculo.setCombustible(
                    combustibleService
                            .buscarPorId(combustibleId));

            vehiculo.setTransmision(
                    transmisionService
                            .buscarPorId(transmisionId));

            Usuario usuario = usuarioService
                    .buscarPorCorreo(principal.getName());

            vehiculo.setRegistradoPor(usuario);

            vehiculoService.guardarValidado(vehiculo);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener(
                            "success.vehicleSaved"));

            return "redirect:/admin/vehiculos";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "error",
                    e.getMessage());

        } catch (DataIntegrityViolationException e) {

            model.addAttribute(
                    "error",
                    mensajeService.obtener(
                            "error.vehicleSave"));
        }

        if (vehiculo.getId() != null) {

            Vehiculo existente = vehiculoService
                    .buscarPorId(vehiculo.getId());

            if (existente == null) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        mensajeService.obtener(
                                "error.vehicleNotFound"));

                return "redirect:/admin/vehiculos";
            }

            vehiculo.setRegistradoPor(
                    existente.getRegistradoPor());
        }

        model.addAttribute("vehiculo", vehiculo);

        cargarCatalogos(model);

        return "admin/vehiculos/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        Vehiculo vehiculo =
                vehiculoService.buscarPorId(id);

        if (vehiculo == null) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener(
                            "error.vehicleNotFound"));

            return "redirect:/admin/vehiculos";
        }

        model.addAttribute("vehiculo", vehiculo);

        cargarCatalogos(model);

        return "admin/vehiculos/formulario";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            boolean eliminado =
                    vehiculoService.eliminarValidado(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    mensajeService.obtener(
                        eliminado
                            ? "success.vehicleDeleted"
                            : "success.vehicleDeactivated"));

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

        } catch (DataIntegrityViolationException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    mensajeService.obtener(
                            "error.vehicleDelete"));
        }

        return "redirect:/admin/vehiculos";
    }

    private void cargarCatalogos(Model model) {

        model.addAttribute(
                "marcas",
                marcaService.listar());

        model.addAttribute(
                "tipos",
                tipoVehiculoService.listar());

        model.addAttribute(
                "combustibles",
                combustibleService.listar());

        model.addAttribute(
                "transmisiones",
                transmisionService.listar());
    }
}