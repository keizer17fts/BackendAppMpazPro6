package cl.mpaz.contenidos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class GestionDtos {
    private GestionDtos() {
    }

    public record AsignaturaDatos(@NotBlank @Size(max = 255) String nombre, String descripcion) {
    }

    public record AsignaturaVista(Long id, String nombre, String descripcion) {
    }

    public record UnidadDatos(@NotNull Long asignaturaId,
        @NotBlank String clave,
        @NotBlank String nombre,
        int orden) {
    }

    public record UnidadVista(Long id, Long asignaturaId, String clave, String nombre,
        int orden, String estado) {
    }

    public record ObjetivoDatos(@NotNull Long unidadId, @NotBlank String codigo) {
    }

    public record ObjetivoVista(Long id, Long unidadId, String codigo) {
    }

    public record TemaDatos(@NotNull Long unidadId, @NotNull Long objetivoId,
        @NotBlank String titulo, @NotBlank String explicacion,
        String ejemplo, String desafio, int orden) {
    }

    public record TemaVista(Long id, Long unidadId, Long objetivoId, String titulo,
        String explicacion, String ejemplo, String desafio, int orden) {
    }
}
