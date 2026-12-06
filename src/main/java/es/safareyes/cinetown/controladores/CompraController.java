package es.safareyes.cinetown.controladores;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import es.safareyes.cinetown.dtos.CompraDTO;
import es.safareyes.cinetown.dtos.CrearCompraDTO;
import es.safareyes.cinetown.servicios.CompraService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/compras")
@AllArgsConstructor
public class CompraController {

    private final CompraService compraService;




    @PostMapping
    public CompraDTO crearCompra(@Valid @RequestBody CrearCompraDTO dto, @AuthenticationPrincipal Jwt token) {
        comprobarPropietario(dto.idUsuario(), token); // un cliente no puede comprar a nombre de otro
        return compraService.crearCompra(dto);
    }






    @GetMapping("/{codigo}")
    public CompraDTO obtenerCompraPorCodigo(@PathVariable String codigo, @AuthenticationPrincipal Jwt token) {
        CompraDTO compra = compraService.consultarCompraPorCodigo(codigo);
        comprobarPropietario(compra.idUsuario(), token);
        return compra;
    }






    @GetMapping
    public List<CompraDTO> obtenerTodasLasCompras(@AuthenticationPrincipal Jwt token) {
        if (esCliente(token)) {
            return compraService.consultarComprasDeUsuario(idDe(token));
        }
        return compraService.consultarTodasLasCompras();
    }






    @PatchMapping("/{codigo}/cancelar")
    public CompraDTO cancelarCompraPorCodigo(@PathVariable String codigo, @AuthenticationPrincipal Jwt token) {
        // Primero se comprueba de quién es la compra, y después se cancela
        comprobarPropietario(compraService.consultarCompraPorCodigo(codigo).idUsuario(), token);
        return compraService.cancelarCompra(codigo);
    }





    private boolean esCliente(Jwt token) {
        return "CLIENTE".equals(token.getClaimAsString("rol"));
    }

    // El número llega del token como Long, por eso hago que lo devuelva como Number
    private Integer idDe(Jwt token) {
        return ((Number) token.getClaim("uid")).intValue();
    }

    // Un cliente solo puede modificar sus cosas (Error 403)
    private void comprobarPropietario(Integer idPropietario, Jwt token) {
        if (esCliente(token) && !idDe(token).equals(idPropietario)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Esa compra no es tuya");
        }
    }

}
