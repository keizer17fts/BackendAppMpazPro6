package cl.mpaz.actividades.security;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Acceso {
    private Acceso() {
    }

    public record Identidad(Long id, String nombreUsuario, String rol, boolean activo) {
    }

    private static jakarta.servlet.http.HttpServletRequest peticion() {
        return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
    }

    public static Identidad usuario() {
        Object valor = peticion().getAttribute("mpaz.usuario");
        if (!(valor instanceof Identidad identidad)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión");
        return identidad;
    }

    public static String token() {
        return peticion().getHeader("Authorization");
    }

    public static boolean estudiante() {
        return "Estudiante".equals(usuario().rol());
    }

    public static void propio(String nombre) {
        if (!usuario().nombreUsuario().equalsIgnoreCase(nombre))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes consultar ni registrar datos de otro usuario");
    }
}
