package cl.mpaz.actividades.controller;

import cl.mpaz.actividades.dto.GestionDtos.AlternativaDatos;
import cl.mpaz.actividades.dto.GestionDtos.AlternativaVista;
import cl.mpaz.actividades.service.AlternativaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/alternativas")
@Tag(name = "Alternativas - Gestión", description = "CRUD de alternativas de evaluación")
public class AlternativaController {
    private final AlternativaService service;
    public AlternativaController(AlternativaService service) {
        this.service = service;
    }

    @Operation(summary = "Listar alternativas")
    @GetMapping
    public List<AlternativaVista> listar() {
        return service.listar();
    }

    @Operation(summary = "Obtener alternativa por ID")
    @GetMapping("/{id}")
    public AlternativaVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Consultar alternativas de una pregunta")
    @GetMapping("/pregunta/{id}")
    public List<AlternativaVista> porPadre(@PathVariable Long id) {
        return service.porPregunta(id);
    }

    @Operation(summary = "Crear alternativa")
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public AlternativaVista crear(@Valid @RequestBody AlternativaDatos datos) {
        return service.crear(datos);
    }

    @Operation(summary = "Modificar alternativa")
    @PutMapping("/{id}")
    public AlternativaVista actualizar(@PathVariable Long id, @Valid @RequestBody AlternativaDatos datos) {
        return service.actualizar(id, datos);
    }

    @Operation(summary = "Eliminar alternativa sin referencias dependientes")
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}
