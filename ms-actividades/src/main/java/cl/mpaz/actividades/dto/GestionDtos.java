package cl.mpaz.actividades.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class GestionDtos {
    private GestionDtos() {
    }

    public record ActividadDatos(@NotBlank String unidadBase, @NotBlank String titulo,
        @NotBlank String tipo, Integer temaIndice,
        Integer maxIntentos, String instrucciones) {
    }

    public record ActividadEdicion(@NotBlank String titulo, @NotBlank String instrucciones) {
    }

    public record ActividadVista(Long id, String unidadClave, String unidadBase,
        String titulo, String tipo, Integer temaIndice,
        Integer maxIntentos, String instrucciones) {
    }

    public record PreguntaDatos(@NotNull Long actividadId, @NotBlank String enunciado,
        String oa, int orden) {
    }

    public record PreguntaVista(Long id, Long actividadId, String enunciado, String oa, int orden) {
    }

    public record AlternativaDatos(@NotNull Long preguntaId, @NotBlank String texto,
        int indice, boolean correcta) {
    }

    public record AlternativaVista(Long id, Long preguntaId, String texto,
        int indice, boolean correcta) {
    }

    public record ResultadoVista(Long id, Long actividadId, String usuarioNombre,
        int puntaje, int total, String fecha, boolean validado) {
    }

    public record RespuestaVista(Long id, Long resultadoId, Long preguntaId,
        int alternativaIndice, boolean correcta) {
    }
}
