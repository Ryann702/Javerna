package br.edu.ifpb.pweb3.javerna.security;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.Map;
import org.springframework.security.authentication.*;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.web.bind.annotation.*;

@RestController
public class LoginController {
    private final DaoAuthenticationProvider autenticador;
    private final JwtEncoder encoder;

    public LoginController(UserDetailsService usuarios, PasswordEncoder senhas, JwtEncoder encoder) {
        autenticador = new DaoAuthenticationProvider();
        autenticador.setUserDetailsService(usuarios);
        autenticador.setPasswordEncoder(senhas);
        this.encoder = encoder;
    }

    public record Credenciais(@NotBlank String usuario, @NotBlank String senha) {}

    @PostMapping("/api/login")
    public Map<String,String> login(@Valid @RequestBody Credenciais entrada) {
        var usuario = autenticador.authenticate(
                new UsernamePasswordAuthenticationToken(entrada.usuario(), entrada.senha()));
        var agora = Instant.now();
        var perfil = usuario.getAuthorities().iterator().next().getAuthority().substring("ROLE_".length());
        var claims = JwtClaimsSet.builder().subject(usuario.getName()).issuedAt(agora)
                .expiresAt(agora.plusSeconds(3600)).claim("scope", perfil).build();
        var header = JwsHeader.with(MacAlgorithm.HS256).build();
        return Map.of("token", encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue());
    }
}
