package cl.mpaz.usuarios.service;

import cl.mpaz.usuarios.dto.UsuarioVista;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class SesionService {
    private final UsuarioService usuarios;
    private final ConcurrentHashMap<String, Sesion> sesiones = new ConcurrentHashMap<>();
    private record Sesion(Long usuarioId, Instant vence) {
    }

    public record LoginVista(Long id, String nombreUsuario, String rol, boolean activo, String token) {
    }

    public SesionService(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    public LoginVista abrir(UsuarioVista usuario) {
        sesiones.entrySet().removeIf(e -> e.getValue().vence().isBefore(Instant.now()));
        String token = UUID.randomUUID().toString() + UUID.randomUUID();
        sesiones.put(token, new Sesion(usuario.id(), Instant.now().plusSeconds(28800)));
        return new LoginVista(usuario.id(), usuario.nombreUsuario(), usuario.rol(), usuario.activo(), token);
    }

    public UsuarioVista verificar(String cabecera) {
        String token = token(cabecera);
        Sesion sesion = sesiones.get(token);
        if (sesion == null || !sesion.vence().isAfter(Instant.now())) {
            sesiones.remove(token);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida o vencida");
        }
        UsuarioVista usuario = usuarios.obtener(sesion.usuarioId());
        if (!usuario.activo()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario inactivo");
        return usuario;
    }

    public void cerrar(String cabecera) {
        sesiones.remove(token(cabecera));
    }

    private String token(String cabecera) {
        if (cabecera == null || !cabecera.startsWith("Bearer ") || cabecera.length() <= 7)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión");
        return cabecera.substring(7);
    }
}
