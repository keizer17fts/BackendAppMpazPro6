package cl.mpaz.contenidos.controller;

import cl.mpaz.contenidos.dto.GestionDtos.TemaDatos;
import cl.mpaz.contenidos.dto.GestionDtos.TemaVista;
import cl.mpaz.contenidos.service.TemaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/temas")
@Tag(name = "Temas - Gestión", description = "CRUD para la entidad TEMA de ms-contenidos")
public class TemaController {
    private final TemaService service;
    public TemaController(TemaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar temas")
    @GetMapping
    public List<TemaVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener tema por ID")
    @GetMapping("/{id}")
    public TemaVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crear tema")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TemaVista crear(@Valid @RequestBody TemaDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Modificar tema")
    @PutMapping("/{id}")
    public TemaVista actualizar(@PathVariable Long id, @Valid @RequestBody TemaDatos datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar tema si no tiene referencias")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
