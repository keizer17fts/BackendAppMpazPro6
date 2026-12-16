package cl.mpaz.actividades.controller;

import cl.mpaz.actividades.dto.ActividadDtos.*;
import cl.mpaz.actividades.service.ActividadService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ActividadesController {
    private final ActividadService service;
    public ActividadesController(ActividadService service) {
        this.service = service;
    }

    @GetMapping("/actividades/unidad/{clave}/completa")
    public Map<String, Boolean> completa(@PathVariable String clave, @RequestParam int totalTemas) {
        return service.listaParaAutorizar(clave, totalTemas);
    }

    @GetMapping("/actividades/unidad/{clave}")
    public ActividadVista pruebaFinal(@PathVariable String clave) {
        return service.pruebaFinal(clave);
    }

    @GetMapping("/actividades/tema/{clave}/{indice}")
    public ActividadVista practica(@PathVariable String clave, @PathVariable int indice) {
        return service.practica(clave, indice);
    }

    @GetMapping("/actividades/unidad/{clave}/intentos/{usuario}")
    public IntentosVista intentos(@PathVariable String clave, @PathVariable String usuario) {
        return service.intentos(clave, usuario);
    }

    @PutMapping("/actividades/unidad/{clave}/intentos")
    public ActividadVista configurar(@PathVariable String clave, @Valid @RequestBody ConfigurarIntentos pedido) {
        return service.configurarIntentos(clave, pedido.maxIntentos());
    }

    @PutMapping("/actividades/tema/{clave}/{indice}")
    public ActividadVista asignar(@PathVariable String clave, @PathVariable int indice,
        @Valid @RequestBody AsignarPractica pedido) {
        return service.asignarPractica(clave, indice, pedido);
    }

    @PutMapping("/actividades/tema/{clave}/{indice}/completa")
    public ActividadVista guardarPracticaCompleta(
        @PathVariable String clave,
        @PathVariable int indice,
        @Valid @RequestBody GuardarPractica pedido
    ) {
        return service.guardarPracticaCompleta(clave, indice, pedido);
    }

    @PostMapping("/actividades/tema/{clave}/{indice}/preguntas")
    @ResponseStatus(HttpStatus.CREATED)
    public ActividadVista agregarPregunta(@PathVariable String clave, @PathVariable int indice,
        @Valid @RequestBody NuevaPregunta pedido) {
        return service.agregarPregunta(clave, indice, pedido);
    }

    @PostMapping("/resultados") @ResponseStatus(HttpStatus.CREATED)
    public ResultadoVista registrar(@Valid @RequestBody EnvioResultado env) {
        return service.registrar(env);
    }

    @GetMapping("/resultados")
    public List<ResultadoVista> resultados() {
        return service.todos();
    }

    @GetMapping("/resultados/usuario/{nombre}")
    public List<ResultadoVista> deUsuario(@PathVariable String nombre) {
        return service.deUsuario(nombre);
    }

    @GetMapping("/resultados/{id}/informe")
    public InformeVista informe(@PathVariable Long id) {
        return service.informe(id);
    }

    @PutMapping("/resultados/{id}/validar")
    public ResultadoVista validar(@PathVariable Long id) {
        return service.validar(id);
    }
}
