package cl.mpaz.contenidos.client;

import cl.mpaz.contenidos.security.Acceso;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Component
public class ActividadesClient {
    private final RestClient cliente;
    public ActividadesClient(@org.springframework.beans.factory.annotation.Value("${mpaz.actividades.url:http://127.0.0.1:8083}") String url) {
        var fabrica = new org.springframework.http.client.SimpleClientHttpRequestFactory();
        fabrica.setConnectTimeout(2000);
        fabrica.setReadTimeout(3000);
        cliente = RestClient.builder().baseUrl(url).requestFactory(fabrica).build();
    }

    public void comprobar(String clave, int totalTemas) {
        Map<?,?> respuesta;
        try {
            respuesta = cliente.get().uri("/api/actividades/unidad/{clave}/completa?totalTemas={total}", clave, totalTemas).header("Authorization", Acceso.token()).retrieve().body(Map.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo comprobar las actividades");
        }
        if (respuesta == null || !Boolean.TRUE.equals(respuesta.get("lista")))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cada tema necesita una práctica completa y cada unidad una prueba final");
    }
}
