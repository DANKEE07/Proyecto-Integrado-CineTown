package es.safareyes.cinetown.dtos;

// Respuesta del registro y del login (hago que no devuelva la contraseña a posta, porque no tendría mucho sentido)
public record SesionUsuarioDTO(
        String token,
        Integer id,
        String username,
        String rol
) {
}
