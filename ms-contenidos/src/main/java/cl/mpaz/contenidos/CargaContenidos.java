package cl.mpaz.contenidos;

import cl.mpaz.contenidos.model.*;
import cl.mpaz.contenidos.repository.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.io.ClassPathResource;
import java.util.*;

@Configuration public class CargaContenidos {
    @Bean CommandLineRunner cargar(
        AsignaturaRepository asignaturas,
        UnidadRepository unidades,
        ObjetivoRepository objetivos,
        TemaRepository temas,
        ObjectMapper mapper
    ) {
        return args -> {
            JsonNode raiz = mapper.readTree(new ClassPathResource("contenidos-iniciales.json").getInputStream());
            for (JsonNode node: raiz) {
                String clave = node.get("clave").asText();
                if (unidades.findByClave(clave).isPresent()) continue;
                String nombre = node.get("asignatura").asText();
                Asignatura a = asignaturas.findByNombreIgnoreCase(nombre).orElseGet(() -> asignaturas.save(new Asignatura(nombre, "Contenido de sexto básico")));
                Unidad u = unidades.save(new Unidad(a, clave, node.get("nombre").asText(), node.get("orden").asInt(), node.get("estado").asText()));
                Map<String, ObjetivoAprendizaje> codes = new LinkedHashMap<>();
                int orden = 0;
                for (JsonNode item: node.get("temas")) {
                    String codigo = item.get("oa").asText();
                    ObjetivoAprendizaje oa = codes.get(codigo);
                    if (oa == null) {
                        oa = objetivos.save(new ObjetivoAprendizaje(u, codigo));
                        codes.put(codigo, oa);
                    }
                    temas.save(new Tema(u, oa, item.get("titulo").asText(), item.get("explicacion").asText(), item.get("ejemplo").asText(), item.get("desafio").asText(),++orden));
                }
            }
        };
    }
}
