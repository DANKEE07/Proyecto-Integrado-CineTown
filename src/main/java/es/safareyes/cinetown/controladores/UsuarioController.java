package es.safareyes.cinetown.controladores;

import es.safareyes.cinetown.dtos.LoginDTO;
import es.safareyes.cinetown.dtos.RegistroDTO;
import es.safareyes.cinetown.dtos.SesionUsuarioDTO;
import es.safareyes.cinetown.servicios.UsuarioService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@AllArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;



    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public SesionUsuarioDTO registro(@Valid @RequestBody RegistroDTO dto) {
        return usuarioService.registrar(dto);
    }



    @PostMapping("/login")
    public SesionUsuarioDTO login(@Valid @RequestBody LoginDTO dto) {
        return usuarioService.login(dto);
    }
}
