package cl.mpaz.contenidos.controller;

import cl.mpaz.contenidos.dto.GestionDtos.UnidadDatos;
import cl.mpaz.contenidos.dto.GestionDtos.UnidadVista;
import cl.mpaz.contenidos.service.UnidadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/unidades")
@Tag(name = "Unidads - Gestión", description = "CRUD para la entidad UNIDAD de ms-contenidos")
public class UnidadController {
    private final UnidadService service;
    public UnidadController(UnidadService service) {
        this.service = service;
    }

    @Operation(summary = "Listar unidades")
    @GetMapping
    public List<UnidadVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener unidad por ID")
    @GetMapping("/{id}")
    public UnidadVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear unidad")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnidadVista crear(@Valid @RequestBody UnidadDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Modificar unidad")
    @PutMapping("/{id}")
    public UnidadVista actualizar(@PathVariable Long id, @Valid @RequestBody UnidadDatos datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar unidad si no tiene referencias")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
