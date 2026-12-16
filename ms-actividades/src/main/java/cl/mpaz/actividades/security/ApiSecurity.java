package cl.mpaz.actividades.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ApiSecurity extends OncePerRequestFilter {
    private final org.springframework.web.client.RestClient cliente;
    public ApiSecurity(@org.springframework.beans.factory.annotation.Value("${mpaz.usuarios.url:http://127.0.0.1:8081}") String url) {
        var fabrica = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout(3000);
        cliente = org.springframework.web.client.RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    private Acceso.Identidad verificar(String token) {
        if (token == null || !token.startsWith("Bearer ")) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
        try {
            Acceso.Identidad usuario = cliente.get().uri("/api/usuarios/sesion").header("Authorization", token).retrieve().body(Acceso.Identidad.class);
            if (usuario == null || !usuario.activo()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
            return usuario;
        } catch (org.springframework.web.client.HttpClientErrorException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
        } catch (org.springframework.web.client.RestClientException e) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private boolean publica(String ruta, boolean get, boolean post) {
        return get && ruta.equals("/api/salud");
    }

    private boolean permitido(String ruta, String metodo, String rol) {
        boolean get = metodo.equals("GET"), post = metodo.equals("POST"), put = metodo.equals("PUT");
        if (rol.equals("Estudiante")) return get && ruta.matches("/api/actividades/unidad/[^/]+(?:/intentos/[^/]+)?|/api/actividades/tema/[^/]+/[^/]+") ||
            post && ruta.equals("/api/resultados");
        if (rol.equals("UTP")) return get && ruta.matches("/api/actividades/unidad/[^/]+(?:/completa)?|/api/actividades/tema/[^/]+/[^/]+");
        if (rol.equals("Docente")) return get || put && ruta.matches("/api/actividades/unidad/[^/]+/intentos|/api/actividades/tema/[^/]+/[^/]+(?:/completa)?|/api/resultados/[0-9]+/validar") ||
            post && ruta.matches("/api/actividades/tema/[^/]+/[^/]+/preguntas");
        return false;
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
