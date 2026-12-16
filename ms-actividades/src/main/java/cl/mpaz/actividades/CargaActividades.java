package cl.mpaz.actividades;

import cl.mpaz.actividades.model.*;
import cl.mpaz.actividades.repository.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import java.util.*;

@Configuration
public class CargaActividades {
    @Bean
    CommandLineRunner cargar(ActividadRepository actividades, PreguntaRepository preguntas,
        AlternativaRepository alternativas, ObjectMapper mapper) {
        return args -> {
            JsonNode raiz = mapper.readTree(new ClassPathResource("preguntas-iniciales.json").getInputStream());
            JsonNode contenidos = mapper.readTree(new ClassPathResource("contenidos-para-practicas.json").getInputStream());
            Map<String, JsonNode> unidadTemas = new HashMap<>();
            for (JsonNode u: contenidos) unidadTemas.put(u.path("clave").asText(), u.path("temas"));
            for (JsonNode nodo: raiz) {
                String clave = nodo.path("clave").asText();
                Actividad finalUnidad = actividades.findByUnidadClave(clave).orElseGet(() ->
                    actividades.save(new Actividad(clave, "Prueba final de " + clave)));
                if (finalUnidad.tipo == null || finalUnidad.tipo.isBlank()) finalUnidad.tipo = "PRUEBA_FINAL";
                finalUnidad.temaIndice = null;
                finalUnidad.unidadBase = clave;
                if (finalUnidad.maxIntentos == null || finalUnidad.maxIntentos<1) finalUnidad.maxIntentos = 2;
                // No reemplazar ediciones guardadas en H2 al reiniciar el microservicio.
                if (finalUnidad.titulo == null || finalUnidad.titulo.isBlank() || finalUnidad.titulo.equals("Prueba final de " + clave))
                    finalUnidad.titulo = "Prueba final de la unidad: " + clave;
                if (finalUnidad.instrucciones == null || finalUnidad.instrucciones.isBlank() ||
                    finalUnidad.instrucciones.equals("Lee cada pregunta y selecciona una alternativa."))
                finalUnidad.instrucciones = "Evaluación final de la unidad. Cada envío consume un intento.";
                actividades.save(finalUnidad);
                if (preguntas.findByActividadIdOrderByOrdenAsc(finalUnidad.id).isEmpty()) {
                    guardarPreguntas(finalUnidad, nodo.path("preguntas"), preguntas, alternativas);
                }
                JsonNode temas = unidadTemas.get(clave);
                if (temas == null || !temas.isArray()) continue;
                int indice = 0;
                for (JsonNode tema: temas) {
                    String practicaClave = clave + "__T" + indice;
                    final int posicion = indice;
                    Actividad practica = actividades.findByUnidadClave(practicaClave).orElseGet(() -> {
                            Actividad nuevo = new Actividad(practicaClave, "Práctica: " + tema.path("titulo").asText());
                            nuevo.tipo = "PRACTICA_TEMA";
                            nuevo.temaIndice = posicion;
                            nuevo.instrucciones = "Actividad de aprendizaje del tema. Intentos ilimitados.";
                            return actividades.save(nuevo);
                        });
                    if (practica.tipo == null || practica.tipo.isBlank()) practica.tipo = "PRACTICA_TEMA";
                    practica.temaIndice = indice;
                    practica.unidadBase = clave;
                    actividades.save(practica);
                    if (preguntas.findByActividadIdOrderByOrdenAsc(practica.id).isEmpty()) {
                        JsonNode seleccion = tema.path("preguntaPractica");
                        if (seleccion.isObject()) guardarUnaPregunta(practica, seleccion, 1, preguntas, alternativas);
                    }
                    indice++;
                }
            }
        };
    }

    private static void guardarPreguntas(Actividad a, JsonNode lista, PreguntaRepository preguntas, AlternativaRepository alternativas) {
        int orden = 0;
        for (JsonNode nodo: lista) guardarUnaPregunta(a, nodo,++orden, preguntas, alternativas);
    }

    private static void guardarUnaPregunta(Actividad a, JsonNode nodo, int orden,
        PreguntaRepository preguntas, AlternativaRepository alternativas) {
        Pregunta p = preguntas.save(new Pregunta(a, nodo.path("enunciado").asText(), nodo.path("oa").asText(), orden));
        int correcta = nodo.path("correcta").asInt();
        int indice = 0;
        for (JsonNode alt: nodo.path("alternativas")) {
            alternativas.save(new Alternativa(p, alt.asText(), indice, indice == correcta));
            indice++;
        }
    }
}
