package cl.mpaz.usuarios.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ApiSecurity extends OncePerRequestFilter {
    private final cl.mpaz.usuarios.service.SesionService sesiones;
    public ApiSecurity(cl.mpaz.usuarios.service.SesionService sesiones) {
        this.sesiones = sesiones;
    }

    private Acceso.Identidad verificar(String token) {
        var u = sesiones.verificar(token);
        return new Acceso.Identidad(u.id(), u.nombreUsuario(), u.rol(), u.activo());
    }

    private boolean publica(String ruta, boolean get, boolean post) {
        if (post &&(ruta.equals("/api/usuarios/login") || ruta.equals("/api/usuarios/registro"))) return true;
        return get && ruta.equals("/api/salud");
    }

    private boolean permitido(String ruta, String metodo, String rol) {
        boolean get = metodo.equals("GET"), post = metodo.equals("POST"), put = metodo.equals("PUT");
        if (ruta.equals("/api/usuarios/sesion") && get || ruta.equals("/api/usuarios/logout") && post) return true;
        return get && !rol.equals("Estudiante") && ruta.startsWith("/api/usuarios");
    }

    @Override protected void doFilterInternal(
        HttpServletRequest req,
        HttpServletResponse res,
        FilterChain chain
    ) throws ServletException, IOException {
        String ruta = req.getRequestURI().substring(req.getContextPath().length()), metodo = req.getMethod();
        if (ruta.contains(";") || ruta.contains("//") || ruta.toLowerCase(java.util.Locale.ROOT).contains("%2f") ||
            ruta.toLowerCase(java.util.Locale.ROOT).contains("%5c")) {
            res.sendError(400);
            return;
        }
        ruta = org.springframework.web.util.UriUtils.decode(ruta, java.nio.charset.StandardCharsets.UTF_8);
        if (ruta.contains(";") || ruta.contains("//")) {
            res.sendError(400);
            return;
        }
        if (!ruta.startsWith("/api/") || publica(ruta, metodo.equals("GET"), metodo.equals("POST"))) {
            chain.doFilter(req, res);
            return;
        }
        Acceso.Identidad usuario;
        try {
            usuario = verificar(req.getHeader("Authorization"));
        } catch (ResponseStatusException e) {
            res.sendError(e.getStatusCode().value());
            return;
        }
        if (!permitido(ruta, metodo, usuario.rol())) {
            res.sendError(403);
            return;
        }
        req.setAttribute("mpaz.usuario", usuario);
        chain.doFilter(req, res);
    }
}
