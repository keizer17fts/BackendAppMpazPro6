package cl.mpaz.actividades.controller;

import cl.mpaz.actividades.dto.GestionDtos.*;
import cl.mpaz.actividades.service.ActividadGestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/actividades")
@Tag(name = "Actividades - Gestión", description = "Prácticas por tema y pruebas finales por unidad")
public class ActividadGestionController {
    private final ActividadGestionService service;
    public ActividadGestionController(ActividadGestionService service) {
        this.service = service;
    }

    @Operation(summary = "Listar todas las actividades")
    @GetMapping
    public List<ActividadVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener actividad por ID")
    @GetMapping("/{id}")
    public ActividadVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear prueba final o práctica de tema")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ActividadVista crear(@Valid @RequestBody ActividadDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Actualizar título e instrucciones; los intentos se configuran por otro endpoint")
    @PutMapping("/{id}")
    public ActividadVista actualizar(@PathVariable Long id, @Valid @RequestBody ActividadEdicion datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar actividad sin resultados ni preguntas asociadas")
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
