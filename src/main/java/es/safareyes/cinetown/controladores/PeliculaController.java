package es.safareyes.cinetown.controladores;

import org.springframework.security.access.prepost.PreAuthorize;
import es.safareyes.cinetown.dtos.CambiarEstadoPeliculaDTO;
import es.safareyes.cinetown.dtos.CrearPeliculaDTO;
import es.safareyes.cinetown.dtos.PeliculaDTO;
import es.safareyes.cinetown.dtos.RecaudacionDTO;
import es.safareyes.cinetown.servicios.PeliculaService;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/peliculas")
@AllArgsConstructor

public class PeliculaController {

    private PeliculaService peliculaService;


    @GetMapping("/{id}")
    public PeliculaDTO consultarPorId(@PathVariable Integer id) {
        return peliculaService.consultarPorIdConGeneros(id);
    }




    @Transactional(readOnly = true)
    @GetMapping()
    public Page<PeliculaDTO> buscarTodasLasPeliculas(@RequestParam(required = false) String genero,
                                                     @RequestParam(required = false) Integer anio,
                                                     @RequestParam(required = false) String clasificacion,
                                                     @RequestParam(required = false) String titulo,
                                                     @RequestParam(required = false) Boolean activo,
                                                     @PageableDefault(sort = "id", direction = Sort.Direction.ASC) Pageable page) {
        return peliculaService.buscarTodasLasPeliculas(genero,clasificacion,titulo,anio,activo,page);
    }




    @PostMapping()
    public PeliculaDTO crearPelicula(@Valid @RequestBody CrearPeliculaDTO dto) {
        return peliculaService.crearPelicula(dto);
    }




    @PutMapping("/{id}")
    public PeliculaDTO modificarPelicula(@PathVariable Integer id, @Valid @RequestBody CrearPeliculaDTO dto) {
        return peliculaService.modificarPelicula(id, dto);
    }




    @PatchMapping("/{id}/cartelera")
    public PeliculaDTO cambiarEstadoPelicula(@PathVariable Integer id, @Valid @RequestBody CambiarEstadoPeliculaDTO dto) {
        return peliculaService.cambiarEstadoPelicula(id, dto);
    }


    // Ver la recaudación del dinero total
    // (Si una pelicula está deasctivada, sale null en el postman)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/recaudacion")
    public RecaudacionDTO consultarRecaudacion(@PathVariable Integer id) {
        return peliculaService.consultarRecaudacion(id);
    }


}
