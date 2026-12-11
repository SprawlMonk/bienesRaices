package qro.core.bienesRaices.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Slf4j
@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        Object message = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        Object uri = request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);

        int statusCode = 500;
        if (status != null) {
            try {
                statusCode = Integer.parseInt(status.toString());
            } catch (NumberFormatException ignored) {
            }
        }

        log.error("Error capturado HTTP {}: uri={}, message={}", statusCode, uri, message);

        if (statusCode == HttpStatus.NOT_FOUND.value()) {
            return "redirect:/error/404";
        } else if (statusCode == HttpStatus.FORBIDDEN.value()) {
            return "redirect:/error/403";
        } else if (statusCode == HttpStatus.UNAUTHORIZED.value()) {
            return "redirect:/login";
        }

        return "redirect:/error/500";
    }

    @GetMapping("/error/403")
    public String error403(Model model) {
        log.warn("Visualizando vista de error 403 (Acceso Denegado)");
        model.addAttribute("status", 403);
        model.addAttribute("error", "Acceso Denegado");
        model.addAttribute("message", "No posee los permisos necesarios para acceder al recurso solicitado.");
        return "403";
    }

    @GetMapping("/error/404")
    public String error404(Model model) {
        log.warn("Visualizando vista de error 404 (Recurso No Encontrado)");
        model.addAttribute("status", 404);
        model.addAttribute("error", "Página No Encontrada");
        model.addAttribute("message", "El recurso o página que busca no existe o fue movido.");
        return "404";
    }

    @GetMapping("/error/500")
    public String error500(Model model) {
        log.error("Visualizando vista de error 500 (Error Interno)");
        model.addAttribute("status", 500);
        model.addAttribute("error", "Error Interno del Servidor");
        model.addAttribute("message", "Ocurrió un error inesperado al procesar su solicitud.");
        return "500";
    }
}
