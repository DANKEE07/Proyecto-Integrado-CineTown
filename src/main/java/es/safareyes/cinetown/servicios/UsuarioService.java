package es.safareyes.cinetown.servicios;

import es.safareyes.cinetown.dtos.LoginDTO;
import es.safareyes.cinetown.dtos.RegistroDTO;
import es.safareyes.cinetown.dtos.SesionUsuarioDTO;
import es.safareyes.cinetown.modelos.Usuario;
import es.safareyes.cinetown.repositorios.IUsuarioRepository;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@AllArgsConstructor
public class UsuarioService {


    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;




    public SesionUsuarioDTO registrar(RegistroDTO dto) {
        if (usuarioRepository.existsByUsername(dto.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este usuario ya existe");
        }
        Usuario usuario = new Usuario();
        usuario.setUsername(dto.username());
        usuario.setPassword(passwordEncoder.encode(dto.password())); // Hace que la contraseña se guarde cifrada
        usuario.setRol("CLIENTE");
        return crearSesion(usuarioRepository.save(usuario));
    }




    public SesionUsuarioDTO login(LoginDTO dto) {
        // Mismo error si falla el usuario o la contraseña
        Usuario usuario = usuarioRepository.findByUsername(dto.username())
                .filter(u -> passwordEncoder.matches(dto.password(), u.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
        return crearSesion(usuario);
    }



    // Genera el token, que caduca a los 60 minutos
    private SesionUsuarioDTO crearSesion(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .subject(usuario.getUsername())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(60, ChronoUnit.MINUTES))
                .claim("uid", usuario.getId())
                .claim("rol", usuario.getRol())
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
        return new SesionUsuarioDTO(token, usuario.getId(), usuario.getUsername(), usuario.getRol());
    }
}
