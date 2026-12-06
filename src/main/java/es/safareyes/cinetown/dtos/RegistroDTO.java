package es.safareyes.cinetown.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Datos para crear una cuenta, no se pide el rol porque se podrían registrar como ADMIN y tener acceso a cosas que no deben
public record RegistroDTO(
        @NotBlank String username,
        @NotBlank @Size(min = 6) String password
) {
}
