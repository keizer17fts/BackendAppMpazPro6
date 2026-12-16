package cl.mpaz.contenidos.controller;

import cl.mpaz.contenidos.dto.GestionDtos.AsignaturaDatos;
import cl.mpaz.contenidos.dto.GestionDtos.AsignaturaVista;
import cl.mpaz.contenidos.service.AsignaturaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/asignaturas")
@Tag(name = "Asignaturas - Gestión", description = "CRUD para la entidad ASIGNATURA de ms-contenidos")
public class AsignaturaController {
    private final AsignaturaService service;
    public AsignaturaController(AsignaturaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar asignaturas")
    @GetMapping
    public List<AsignaturaVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener asignatura por ID")
    @GetMapping("/{id}")
    public AsignaturaVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear asignatura")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AsignaturaVista crear(@Valid @RequestBody AsignaturaDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Modificar asignatura")
    @PutMapping("/{id}")
    public AsignaturaVista actualizar(@PathVariable Long id, @Valid @RequestBody AsignaturaDatos datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar asignatura si no tiene referencias")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
