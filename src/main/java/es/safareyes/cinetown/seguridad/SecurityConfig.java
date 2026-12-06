package es.safareyes.cinetown.seguridad;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean

    public SecurityFilterChain filtros(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Modifico qué usuarios pueden acceder a cada endpoint
                        .requestMatchers("/api/v1/auth/**", "/error").permitAll()
                        .requestMatchers("/api/v1/peliculas/*/recaudacion").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/peliculas/**", "/api/v1/generos", "/api/v1/sesiones/**").permitAll()
                        .requestMatchers("/api/v1/peliculas/**", "/api/v1/sesiones/**", "/api/v1/informes/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/salas").hasAnyRole("ADMIN", "TAQUILLA")
                        .requestMatchers(HttpMethod.POST, "/api/v1/compras").hasAnyRole("CLIENTE", "TAQUILLA")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/compras/*/cancelar").hasAnyRole("CLIENTE", "TAQUILLA")
                        .anyRequest().authenticated()
                )
                // Lee la cabecera y valida el token
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt -> jwt.jwtAuthenticationConverter(conversorRoles())));
        return http.build();
    }




    // Le dice a Spring que el rol está en el campo "rol" del token
    private JwtAuthenticationConverter conversorRoles() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }



    // Cifra las contraseñas antes de guardarlas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private SecretKey clave(String secreto) {
        return new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }



    // Crea (firma) los tokens
    @Bean
    public JwtEncoder jwtEncoder(@Value("${jwt.secret}") String secreto) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(clave(secreto)));
    }


    // Comprueba la firma de los tokens que llegan
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.secret}") String secreto) {
        return NimbusJwtDecoder.withSecretKey(clave(secreto)).macAlgorithm(MacAlgorithm.HS256).build();
    }
}



// Lo del CRSF lo desactivo porque hay un tipo de ataque en el que una página
// maliciosa intenta conseguir que un usuario autenticado realice una acción sin
// darse cuenta y también porque se utiliza autenticación mediante JWT
// y no una autenticación tradicional basada en sesiones y cookies.