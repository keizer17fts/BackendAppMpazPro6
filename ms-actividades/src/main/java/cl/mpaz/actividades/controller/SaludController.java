package cl.mpaz.actividades.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
public class SaludController {
    @GetMapping("/api/salud") public Map<String, String> salud() {
        return Map.of("estado", "OK");
    }
}
