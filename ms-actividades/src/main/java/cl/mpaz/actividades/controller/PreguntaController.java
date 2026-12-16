package cl.mpaz.actividades.controller;

import cl.mpaz.actividades.dto.GestionDtos.PreguntaDatos;
import cl.mpaz.actividades.dto.GestionDtos.PreguntaVista;
import cl.mpaz.actividades.service.PreguntaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/preguntas")
@Tag(name = "Preguntas - Gestión", description = "CRUD de preguntas de evaluación")
public class PreguntaController {
    private final PreguntaService service;
    public PreguntaController(PreguntaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar preguntas")
    @GetMapping
    public List<PreguntaVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener pregunta por ID")
    @GetMapping("/{id}")
    public PreguntaVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Consultar preguntas de una actividad")
    @GetMapping("/actividad/{id}")
    public List<PreguntaVista> porPadre(@PathVariable Long id) {
        return service.porActividad(id);
    }

    @Operation(summary = "Crear pregunta")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public PreguntaVista crear(@Valid @RequestBody PreguntaDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Modificar pregunta")
    @PutMapping("/{id}")
    public PreguntaVista actualizar(@PathVariable Long id, @Valid @RequestBody PreguntaDatos datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar pregunta sin referencias dependientes")
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
