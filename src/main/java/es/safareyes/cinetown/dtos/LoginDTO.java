package es.safareyes.cinetown.dtos;

import jakarta.validation.constraints.NotBlank;

// Para iniciar sesión
public record LoginDTO(
        @NotBlank String username,
        @NotBlank String password
) {
}
