package es.safareyes.cinetown.dtos;

import java.util.List;

public record PeliculaDTO(
        Integer id,
        Boolean activo,
        // Le he añadido también para que muestre si está activo, que me he dado
        // cuenta que no lo tenía puesto, y me gustaba que también se muestre
        Integer anio,
        String titulo,
        String clasificacion,
        Integer duracion,
        String sinopsis,
        List<GeneroDTO> generos
) {
}
