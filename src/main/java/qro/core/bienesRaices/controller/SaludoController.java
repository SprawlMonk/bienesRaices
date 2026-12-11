package qro.core.bienesRaices.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class SaludoController {

    @GetMapping("/saludo")
    public Map<String, String> obtenerSaludo() {
        log.info("Endpoint de prueba API /api/saludo invocado");
        return Collections.singletonMap("mensaje", "Hola mundo");
    }
}
