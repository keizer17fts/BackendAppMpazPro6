package cl.mpaz.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record Credenciales(
    @NotBlank(message = "El usuario es obligatorio") String nombreUsuario,
    @NotBlank(message = "La contraseña es obligatoria") String contrasena
) {
}
