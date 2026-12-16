package cl.mpaz.actividades.controller;

import cl.mpaz.actividades.dto.GestionDtos.ResultadoVista;
import cl.mpaz.actividades.service.ResultadoConsultaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/resultados")
@Tag(name = "Resultados - Consultas", description = "Los resultados se crean sólo al enviar actividades por /api/resultados")
public class ResultadoController {
    private final ResultadoConsultaService service;
    public ResultadoController(ResultadoConsultaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar todos los resultados")
    @GetMapping
    public List<ResultadoVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Consultar resultado por ID")
    @GetMapping("/{id}")
    public ResultadoVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Consultar resultados de un estudiante")
    @GetMapping("/usuario/{usuario}")
    public List<ResultadoVista> porUsuario(@PathVariable String usuario) {
        return service.porUsuario(usuario);
    }
}
