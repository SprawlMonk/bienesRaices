package qro.core.bienesRaices.transaccion.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import qro.core.bienesRaices.propiedad.service.PropiedadService;
import qro.core.bienesRaices.transaccion.model.dto.TransaccionDTO;
import qro.core.bienesRaices.transaccion.model.entity.Transaccion;
import qro.core.bienesRaices.transaccion.service.TransaccionService;
import qro.core.bienesRaices.usuario.service.UsuarioService;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/compra")
@RequiredArgsConstructor
public class CompraController {

    private final TransaccionService transaccionService;
    private final PropiedadService propiedadService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listarCompras(@RequestParam(value = "buscar", required = false) String buscar,
                                Model model) {
        log.debug("Listando compras/transacciones. Filtro: {}", buscar);
        List<Transaccion> transacciones;
        if (buscar != null && !buscar.trim().isEmpty()) {
            transacciones = transaccionService.buscar(buscar.trim());
            model.addAttribute("buscar", buscar);
        } else {
            transacciones = transaccionService.readAll();
        }

        model.addAttribute("transacciones", transacciones);
        model.addAttribute("propiedades", propiedadService.readAll());
        model.addAttribute("usuarios", usuarioService.readAll());

        if (!model.containsAttribute("transaccion")) {
            model.addAttribute("transaccion", new TransaccionDTO());
        }
        if (!model.containsAttribute("modoEdicion")) {
            model.addAttribute("modoEdicion", false);
        }
        model.addAttribute("message", "Manejo de CRUD de compras");
        return "compra";
    }

    @GetMapping("/nuevo")
    public String nuevaCompra() {
        log.debug("Redirigiendo a formulario de nueva compra");
        return "redirect:/compra";
    }

    @GetMapping("/editar/{id}")
    public String editarCompra(@PathVariable("id") Integer id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        log.debug("Solicitud para editar compra con ID: {}", id);
        try {
            Transaccion transaccion = transaccionService.readOne(id);
            TransaccionDTO transaccionDTO = TransaccionDTO.builder()
                    .transaccionId(transaccion.getTransaccionId())
                    .propiedadId(transaccion.getPropiedad() != null ? transaccion.getPropiedad().getPropiedadId() : null)
                    .compradorId(transaccion.getComprador() != null ? transaccion.getComprador().getUsuarioId() : null)
                    .vendedorId(transaccion.getVendedor() != null ? transaccion.getVendedor().getUsuarioId() : (transaccion.getPropiedad() != null && transaccion.getPropiedad().getUsuario() != null ? transaccion.getPropiedad().getUsuario().getUsuarioId() : null))
                    .precioFinal(transaccion.getPrecioFinal())
                    .build();

            model.addAttribute("transaccion", transaccionDTO);
            model.addAttribute("transacciones", transaccionService.readAll());
            model.addAttribute("propiedades", propiedadService.readAll());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", true);
            model.addAttribute("message", "Manejo de CRUD de compras");
            return "compra";
        } catch (Exception e) {
            log.error("Error al cargar transacción para edición con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró la transacción con ID: " + id);
            return "redirect:/compra";
        }
    }

    @PostMapping("/guardar")
    public String guardarCompra(@Valid @ModelAttribute("transaccion") TransaccionDTO transaccionDTO,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación al guardar compra: {}", bindingResult.getAllErrors());
            model.addAttribute("transacciones", transaccionService.readAll());
            model.addAttribute("propiedades", propiedadService.readAll());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", transaccionDTO.getTransaccionId() != null);
            model.addAttribute("message", "Manejo de CRUD de compras");
            return "compra";
        }

        try {
            if (transaccionDTO.getTransaccionId() != null && transaccionDTO.getTransaccionId() > 0) {
                log.info("Actualizando transacción con ID: {}", transaccionDTO.getTransaccionId());
                transaccionService.update(transaccionDTO.getTransaccionId(), transaccionDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Transacción de compra #" + transaccionDTO.getTransaccionId() + " actualizada exitosamente.");
            } else {
                log.info("Creando nueva transacción de compra");
                Transaccion nueva = transaccionService.crear(transaccionDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Transacción de compra #" + nueva.getTransaccionId() + " registrada exitosamente.");
            }
        } catch (Exception e) {
            log.error("Error al guardar transacción de compra: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "Error al guardar compra: " + e.getMessage());
        }

        return "redirect:/compra";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarCompra(@PathVariable("id") Integer id,
                                 RedirectAttributes redirectAttributes) {
        log.info("Solicitud para eliminar transacción de compra con ID: {}", id);
        try {
            transaccionService.delete(id);
            log.info("Transacción #{} eliminada exitosamente", id);
            redirectAttributes.addFlashAttribute("mensajeExito", "Transacción de compra #" + id + " eliminada exitosamente.");
        } catch (Exception e) {
            log.error("Error al eliminar la transacción con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar la transacción con ID " + id + ".");
        }
        return "redirect:/compra";
    }
}
