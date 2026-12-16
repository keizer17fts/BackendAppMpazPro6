package cl.mpaz.contenidos.controller;

import cl.mpaz.contenidos.dto.ContenidoDtos.*;
import cl.mpaz.contenidos.service.ContenidoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ContenidosController {
    private final ContenidoService service;
    public ContenidosController(ContenidoService service) {
        this.service = service;
    }

    @GetMapping("/asignaturas") public List<AsignaturaVista> asignaturas() {
        return service.asignaturas();
    }

    @GetMapping("/asignaturas/{nombre}/unidades") public List<UnidadVista> unidades(@PathVariable String nombre) {
        return service.unidades(nombre);
    }

    @GetMapping("/unidades/{clave}") public UnidadVista unidad(@PathVariable String clave) {
        return service.unidad(clave);
    }

    @GetMapping("/unidades/{clave}/oas") public List<ObjetivoVista> oas(@PathVariable String clave) {
        return service.oas(clave);
    }

    @GetMapping("/unidades/{clave}/temas") public List<TemaVista> temas(@PathVariable String clave) {
        return service.temas(clave);
    }

    @PostMapping("/unidades/{clave}/temas") @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public TemaVista crearTema(@PathVariable String clave, @Valid @RequestBody NuevoTema datos) {
        return service.crearTema(clave, datos);
    }

    @PutMapping("/unidades/{clave}/revision")
    public UnidadVista solicitarRevision(@PathVariable String clave) {
        return service.solicitarRevision(clave);
    }

    @PutMapping("/unidades/{clave}/estado")
    public UnidadVista cambiarEstadoUnidad(@PathVariable String clave, @Valid @RequestBody EstadoRequest estado) {
        return service.cambiarEstadoUnidad(clave, estado);
    }
}
