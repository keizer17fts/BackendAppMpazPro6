package cl.mpaz.contenidos.controller;

import cl.mpaz.contenidos.dto.GestionDtos.ObjetivoDatos;
import cl.mpaz.contenidos.dto.GestionDtos.ObjetivoVista;
import cl.mpaz.contenidos.service.ObjetivoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/objetivos")
@Tag(name = "Objetivos - Gestión", description = "CRUD para la entidad OBJETIVO de ms-contenidos")
public class ObjetivoController {
    private final ObjetivoService service;
    public ObjetivoController(ObjetivoService service) {
        this.service = service;
    }

    @Operation(summary = "Listar objetivos")
    @GetMapping
    public List<ObjetivoVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener objetivo por ID")
    @GetMapping("/{id}")
    public ObjetivoVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear objetivo")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ObjetivoVista crear(@Valid @RequestBody ObjetivoDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Modificar objetivo")
    @PutMapping("/{id}")
    public ObjetivoVista actualizar(@PathVariable Long id, @Valid @RequestBody ObjetivoDatos datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar objetivo si no tiene referencias")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
