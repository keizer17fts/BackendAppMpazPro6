package cl.mpaz.contenidos.dto;

import jakarta.validation.constraints.*;

public class ContenidoDtos {
    public record AsignaturaVista(Long id, String nombre, String descripcion) {
    }

    public record UnidadVista(Long id, String clave, String nombre, String estado, int orden, int totalTemas) {
    }

    public record ObjetivoVista(Long id, String codigo) {
    }

    public record TemaVista(Long id, String titulo, String oa, String explicacion, String ejemplo, String desafio, int orden) {
    }

    public record NuevoTema(
        @NotNull Long objetivoId,
        @NotBlank @Size(max = 255) String titulo,
        @NotBlank @Size(max = 4000) String explicacion,
        @Size(max = 2000) String ejemplo,
        @Size(max = 2000) String desafio
    ) {
    }

    public record EstadoRequest(@NotBlank String estado) {
    }
}
