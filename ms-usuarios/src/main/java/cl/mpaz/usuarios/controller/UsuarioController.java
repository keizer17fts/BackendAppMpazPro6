package cl.mpaz.usuarios.controller;

import cl.mpaz.usuarios.dto.*;
import cl.mpaz.usuarios.service.UsuarioService;
import cl.mpaz.usuarios.service.SesionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService service;
    private final SesionService sesiones;
    public UsuarioController(UsuarioService service, SesionService sesiones) {
        this.service = service;
        this.sesiones = sesiones;
    }

    @GetMapping public List<UsuarioVista> listar() {
        return service.listar();
    }

    @GetMapping("/{id}") public UsuarioVista obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/nombre/{nombre}") public UsuarioVista porNombre(@PathVariable String nombre) {
        return service.porNombre(nombre);
    }

    @GetMapping("/existe/{nombre}") public Map<String, Boolean> existe(@PathVariable String nombre) {
        return Map.of("existe", service.existe(nombre));
    }

    @PutMapping("/{id}/activo")
    public UsuarioVista cambiarActivo(@PathVariable Long id, @RequestParam boolean activo) {
        return service.cambiarActivo(id, activo);
    }

    @PostMapping("/registro") @ResponseStatus(HttpStatus.CREATED)
    public UsuarioVista registrar(@Valid @RequestBody Credenciales datos) {
        return service.registrar(datos);
    }

    @PostMapping("/login") public SesionService.LoginVista login(@Valid @RequestBody Credenciales datos) {
        return sesiones.abrir(service.login(datos));
    }

    @GetMapping("/sesion") public UsuarioVista sesion(@RequestHeader("Authorization") String token) {
        return sesiones.verificar(token);
    }

    @PostMapping("/logout") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestHeader("Authorization") String token) {
        sesiones.cerrar(token);
    }
}
