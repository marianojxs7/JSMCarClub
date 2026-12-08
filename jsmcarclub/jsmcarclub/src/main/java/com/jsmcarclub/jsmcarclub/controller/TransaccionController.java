
package com.jsmcarclub.jsmcarclub.controller;

import com.jsmcarclub.jsmcarclub.domain.Vehiculo;
import com.jsmcarclub.jsmcarclub.domain.Transaccion;
import com.jsmcarclub.jsmcarclub.service.TransaccionService;
import com.jsmcarclub.jsmcarclub.service.VehiculoService;

import java.security.Principal;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/transacciones")
public class TransaccionController {

    private final TransaccionService transaccionService;
    private final VehiculoService vehiculoService;

    public TransaccionController(
            TransaccionService transaccionService,
            VehiculoService vehiculoService) {

        this.transaccionService = transaccionService;
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public String listar(Model model) {

        List<Transaccion> transacciones =
                transaccionService.listar()
                        .stream()
                        .sorted(Comparator.comparing(
                                Transaccion::getFecha).reversed())
                        .toList();

        double totalIngresos = transacciones.stream()
                .filter(t -> "COMPLETADA".equals(t.getEstado()))
                .mapToDouble(Transaccion::getMonto)
                .sum();

        long completadas = transacciones.stream()
                .filter(t -> "COMPLETADA".equals(t.getEstado()))
                .count();

        model.addAttribute("transacciones", transacciones);
        model.addAttribute("totalIngresos", totalIngresos);
        model.addAttribute("completadas", completadas);

        return "admin/transacciones/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        cargarVehiculosDisponibles(model);

        return "admin/transacciones/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @RequestParam Long vehiculoId,
            @RequestParam Double monto,
            @RequestParam String metodoPago,
            @RequestParam(defaultValue = "false")
                    boolean pagoConfirmado,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            if (!pagoConfirmado) {

                throw new IllegalArgumentException(
                        "Debe confirmar que el pago fue recibido.");
            }

            transaccionService.registrarPublicacionPremium(
                    vehiculoId,
                    monto,
                    metodoPago,
                    principal.getName());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Transacción registrada correctamente. "
                    + "La publicación premium ha sido activada.");

            return "redirect:/admin/transacciones";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("vehiculoId", vehiculoId);
            model.addAttribute("monto", monto);
            model.addAttribute("metodoPago", metodoPago);

            cargarVehiculosDisponibles(model);

            return "admin/transacciones/formulario";
        }
    }

    private void cargarVehiculosDisponibles(Model model) {

        List<Vehiculo> vehiculos =
                vehiculoService.listarActivos()
                        .stream()
                        .filter(v ->
                                !Boolean.TRUE.equals(v.getPremium()))
                        .toList();

        model.addAttribute("vehiculos", vehiculos);
    }
}
