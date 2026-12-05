package es.safareyes.cinetown.dtos;

import java.time.LocalDateTime;

public record DetallesSesionDTO(
        Integer id,
        PeliculaSesionDTO pelicula,
        SalaSesionDTO sala,
        int plazasDisponibles,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        Float precioBase,
        Float precio
) {
}
