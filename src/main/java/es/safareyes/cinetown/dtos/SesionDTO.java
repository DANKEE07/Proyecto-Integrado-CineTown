package es.safareyes.cinetown.dtos;

import es.safareyes.cinetown.modelos.Compra;
import es.safareyes.cinetown.modelos.Pelicula;
import es.safareyes.cinetown.modelos.Sala;

import java.time.LocalDateTime;

public record SesionDTO(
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
