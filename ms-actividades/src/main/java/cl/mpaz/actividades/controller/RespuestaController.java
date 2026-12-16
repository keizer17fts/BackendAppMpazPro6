package cl.mpaz.actividades.controller;

import cl.mpaz.actividades.dto.GestionDtos.RespuestaVista;
import cl.mpaz.actividades.service.RespuestaConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/respuestas")
@Tag(name = "Respuestas - Consultas", description = "Respuestas guardadas al rendir una actividad")
public class RespuestaController {
    private final RespuestaConsultaService service;
    public RespuestaController(RespuestaConsultaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar respuestas registradas")
    @GetMapping
    public List<RespuestaVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Consultar respuesta por ID")
    @GetMapping("/{id}")
    public RespuestaVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Consultar respuestas de un resultado")
    @GetMapping("/resultado/{id}")
    public List<RespuestaVista> porResultado(@PathVariable Long id) {
        return service.porResultado(id);
    }
}
