package cl.mpaz.actividades.client;

import cl.mpaz.actividades.security.Acceso;
import java.util.List;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

@Component
public class ContenidosClient {
    private final RestClient cliente;
    public record Unidad(Long id, String clave, String nombre, String estado) {
    }

    public record Tema(Long id, String titulo, String oa) {
    }

    public ContenidosClient(@org.springframework.beans.factory.annotation.Value("${mpaz.contenidos.url:http://127.0.0.1:8082}") String url) {
        var fabrica = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout(3000);
        cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    public Unidad unidad(String clave) {
        try {
            return cliente.get().uri("/api/unidades/{clave}", clave).header("Authorization", Acceso.token()).retrieve().body(Unidad.class);
        }
        catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), "Contenido no disponible");
        }
        catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-contenidos no disponible");
        }
    }

    public void comprobar(String clave) {
        Unidad u = unidad(clave);
        if (u == null || Acceso.estudiante() && !"Autorizado".equals(u.estado())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unidad no autorizada");
    }

    public Tema tema(String clave, int indice) {
        try {
            Tema[] temas = cliente.get().uri("/api/unidades/{clave}/temas", clave).header("Authorization", Acceso.token()).retrieve().body(Tema[].class);
            if (temas == null || indice<0 || indice >= temas.length) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Tema inexistente");
            return temas[indice];
        } catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), "Tema no disponible");
        }
        catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-contenidos no disponible");
        }
    }

    public void revision(String clave) {
        try {
            cliente.put().uri("/api/unidades/{clave}/revision", clave).header("Authorization", Acceso.token()).retrieve().toBodilessEntity();
        }
        catch (HttpClientErrorException e) {
            throw new ResponseStatusException(e.getStatusCode(), "No se pudo solicitar revisión");
        }
        catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "ms-contenidos no disponible");
        }
    }
}
