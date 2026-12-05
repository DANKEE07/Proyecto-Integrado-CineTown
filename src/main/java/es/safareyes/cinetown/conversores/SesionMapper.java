package es.safareyes.cinetown.conversores;

import es.safareyes.cinetown.dtos.DetallesSesionDTO;
import es.safareyes.cinetown.dtos.SesionDTO;
import es.safareyes.cinetown.modelos.Sesion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SesionMapper {

    @Mapping(source = "pelicula", target = "pelicula")
    @Mapping(source = "sala", target = "sala")
    @Mapping(target = "precio", expression = "java(precioDelDia(sesion))")
        // He puesto esto ya que al hacer el POST, los idSala y idPelicula devolvían "null" en postman
        // así los muestran
    SesionDTO sesionToSesionDTO(Sesion sesion);


    @Mapping(source = "pelicula", target = "pelicula")
    @Mapping(source = "sala", target = "sala")
    @Mapping(source = "fechaHoraInicio", target = "fechaHoraInicio")
    @Mapping(source = "fechaHoraFin", target = "fechaHoraFin")
    @Mapping(target = "precio", expression = "java(precioDelDia(sesion))")
    DetallesSesionDTO sesionToDetallesSesionDTO(Sesion sesion);
    // Le he añadido también para que muestre el Precio del día con el descuento

    List<SesionDTO> sesionesToSesionDTOs(List<Sesion> entity);

    // El prcio con el 30 % de descuento los Miércoles
    default Float precioDelDia(es.safareyes.cinetown.modelos.Sesion sesion) {
        boolean esMiercoles = sesion.getFechaHoraInicio().getDayOfWeek() == java.time.DayOfWeek.WEDNESDAY;
        return esMiercoles ? sesion.getPrecioBase() * 0.70f : sesion.getPrecioBase();
    }

}
