package cl.mpaz.actividades.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;

public class ActividadDtos {
    public record AlternativaVista(int indice, String texto) {
    }

    public record PreguntaVista(Long id, String enunciado, String oa, List<AlternativaVista> alternativas, Integer respuestaCorrecta) {
    }

    public record ActividadVista(Long id, String unidadClave, String titulo, String instrucciones, String tipo,
        Integer temaIndice, Integer maxIntentos, List<PreguntaVista> preguntas) {
    }

    public record EnvioResultado(@NotBlank String usuarioNombre, @NotBlank String unidadClave,
        @NotNull Map<String, Integer> respuestas) {
    }

    public record RevisionRespuesta(String pregunta, String oa, String elegida, String correctaTexto, boolean correcta) {
    }

    public record ResultadoVista(Long id, String usuarioNombre, String unidadClave, String tipo,
        Integer temaIndice, int puntaje, int total, int intento, boolean validado, String fecha,
        List<RevisionRespuesta> revision) {
    }

    public record RendimientoOA(String oa, int correctas, int incorrectas) {
    }

    public record InformeVista(
        ResultadoVista resultado,
        String unidad,
        String docente,
        String fechaValidacion,
        List<RendimientoOA> rendimiento
    ) {
    }

    public record IntentosVista(String unidadClave, String usuarioNombre, int maxIntentos,
        long usados, long restantes, boolean puedeRendir) {
    }

    public record ConfigurarIntentos(@NotNull @Min(1) @Max(20) Integer maxIntentos) {
    }

    public record AsignarPractica(@NotBlank @Size(max = 255) String titulo, @NotBlank @Size(max = 1500) String instrucciones) {
    }

    public record GuardarPractica(
        @NotBlank @Size(max = 255) String titulo,
        @NotBlank @Size(max = 1500) String instrucciones,
        @NotNull List<@Valid NuevaPregunta> preguntas
    ) {
    }

    public record NuevaPregunta(@NotBlank @Size(max = 1000) String enunciado, @NotBlank @Size(max = 255) String oa,
        @NotNull List<@NotBlank @Size(max = 900) String> alternativas, @NotNull Integer correcta) {
    }
}
