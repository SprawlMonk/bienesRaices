package qro.core.bienesRaices.usuario.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import qro.core.bienesRaices.usuario.model.dto.UsuarioDTO;
import qro.core.bienesRaices.usuario.model.entity.Usuario;
import qro.core.bienesRaices.usuario.service.UsuarioService;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping
    public String listarUsuarios(@RequestParam(value = "buscar", required = false) String buscar,
                                 Model model) {
        log.debug("Listando usuarios. Filtro de búsqueda: {}", buscar);
        List<Usuario> usuarios;
        if (buscar != null && !buscar.trim().isEmpty()) {
            Optional<Usuario> encontrado = usuarioService.findByName(buscar.trim());
            usuarios = encontrado.map(Collections::singletonList).orElseGet(Collections::emptyList);
            model.addAttribute("buscar", buscar);
        } else {
            usuarios = usuarioService.readAll();
        }

        model.addAttribute("usuarios", usuarios);

        if (!model.containsAttribute("usuario")) {
            model.addAttribute("usuario", new UsuarioDTO());
        }
        if (!model.containsAttribute("modoEdicion")) {
            model.addAttribute("modoEdicion", false);
        }
        model.addAttribute("message", "Manejo de CRUD de usuarios");
        return "usuarios";
    }

    @GetMapping("/nuevo")
    public String nuevoUsuario() {
        log.debug("Redirigiendo a formulario de nuevo usuario");
        return "redirect:/usuarios";
    }

    @GetMapping("/editar/{id}")
    public String editarUsuario(@PathVariable("id") Integer id,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        log.debug("Solicitud para editar usuario con ID: {}", id);
        try {
            Usuario usuario = usuarioService.readOne(id);
            UsuarioDTO usuarioDTO = UsuarioDTO.builder()
                    .usuarioId(usuario.getUsuarioId())
                    .nombre(usuario.getNombre())
                    .email(usuario.getEmail())
                    .password("") // Por seguridad no enviamos la contraseña existente al form
                    .build();

            model.addAttribute("usuario", usuarioDTO);
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", true);
            model.addAttribute("message", "Manejo de CRUD de usuarios");
            return "usuarios";
        } catch (Exception e) {
            log.error("Error al cargar usuario para edición con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se encontró el usuario con ID: " + id);
            return "redirect:/usuarios";
        }
    }

    @PostMapping("/guardar")
    public String guardarUsuario(@Valid @ModelAttribute("usuario") UsuarioDTO usuarioDTO,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        boolean esNuevo = usuarioDTO.getUsuarioId() == null || usuarioDTO.getUsuarioId() <= 0;
        if (esNuevo && (usuarioDTO.getPassword() == null || usuarioDTO.getPassword().isBlank())) {
            bindingResult.rejectValue("password", "NotBlank", "La contraseña es obligatoria");
        }

        if (bindingResult.hasErrors()) {
            log.warn("Errores de validación al guardar usuario: {}", bindingResult.getAllErrors());
            model.addAttribute("usuarios", usuarioService.readAll());
            model.addAttribute("modoEdicion", usuarioDTO.getUsuarioId() != null);
            model.addAttribute("message", "Manejo de CRUD de usuarios");
            return "usuarios";
        }

        try {
            if (usuarioDTO.getUsuarioId() != null && usuarioDTO.getUsuarioId() > 0) {
                log.info("Actualizando usuario con ID: {}", usuarioDTO.getUsuarioId());
                usuarioService.update(usuarioDTO.getUsuarioId(), usuarioDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Usuario '" + usuarioDTO.getNombre() + "' actualizado exitosamente.");
            } else {
                log.info("Creando nuevo usuario con nombre: {}", usuarioDTO.getNombre());
                usuarioService.crear(usuarioDTO);
                redirectAttributes.addFlashAttribute("mensajeExito", "Usuario '" + usuarioDTO.getNombre() + "' creado exitosamente.");
            }
        } catch (Exception e) {
            log.error("Error al guardar usuario: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "Error al guardar usuario: " + e.getMessage());
        }

        return "redirect:/usuarios";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Integer id,
                                  RedirectAttributes redirectAttributes) {
        log.info("Solicitud para eliminar usuario con ID: {}", id);
        try {
            Usuario usuario = usuarioService.readOne(id);
            String nombre = usuario != null ? usuario.getNombre() : ("ID " + id);
            usuarioService.delete(id);
            log.info("Usuario '{}' eliminado satisfactoriamente", nombre);
            redirectAttributes.addFlashAttribute("mensajeExito", "Usuario '" + nombre + "' eliminado exitosamente.");
        } catch (Exception e) {
            log.error("Error al eliminar el usuario con ID {}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("mensajeError", "No se pudo eliminar el usuario con ID " + id + ". Verifique si tiene dependencias asociadas.");
        }
        return "redirect:/usuarios";
    }
}
