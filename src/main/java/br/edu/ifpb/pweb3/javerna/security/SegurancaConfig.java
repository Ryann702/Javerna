package br.edu.ifpb.pweb3.javerna.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.http.*;
import javax.crypto.KeyGenerator;
import java.time.Instant;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import br.edu.ifpb.pweb3.javerna.exception.ApiExceptionHandler.ErroApi;

@Configuration
@EnableMethodSecurity
public class SegurancaConfig {
    @Bean
    BCryptPasswordEncoder senhas() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService usuarios(BCryptPasswordEncoder encoder, @Value("${JAVERNA_SENHA_ADMIN}") String admin,
                                @Value("${JAVERNA_SENHA_CONSULTA}") String consulta) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin").password(encoder.encode(admin)).roles("ADMIN").build(),
                User.withUsername("consulta").password(encoder.encode(consulta)).roles("CONSULTA").build());
    }

    @Bean
    javax.crypto.SecretKey chave() throws java.security.NoSuchAlgorithmException {
        var gerador = KeyGenerator.getInstance("HmacSHA256");
        return gerador.generateKey();
    }

    @Bean
    JwtEncoder encoder(javax.crypto.SecretKey chave) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(chave));
    }

    @Bean
    JwtDecoder decoder(javax.crypto.SecretKey chave) {
        return NimbusJwtDecoder.withSecretKey(chave).build();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, ObjectMapper json) throws Exception {
        org.springframework.security.web.AuthenticationEntryPoint ausente =
                (req, res, ex) -> responder(json, req, res, 401, "Autenticação necessária.");
        org.springframework.security.web.access.AccessDeniedHandler negado =
                (req, res, ex) -> responder(json, req, res, 403, "Perfil sem permissão.");
        return http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a.requestMatchers(HttpMethod.POST, "/api/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyAuthority("SCOPE_ADMIN", "SCOPE_CONSULTA")
                        .requestMatchers("/api/**").hasAuthority("SCOPE_ADMIN").anyRequest().denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(ausente).accessDeniedHandler(negado))
                .oauth2ResourceServer(o -> o.jwt(j -> {}).authenticationEntryPoint(ausente).accessDeniedHandler(negado))
                .build();
    }

    private void responder(ObjectMapper json, HttpServletRequest req, HttpServletResponse res, int status,
                           String mensagem) throws java.io.IOException {
        res.setStatus(status);
        if (status == 401) res.setHeader("WWW-Authenticate", "Bearer");
        res.setContentType("application/json");
        json.writeValue(res.getOutputStream(), new ErroApi(Instant.now(), status, mensagem, req.getRequestURI(), List.of()));
    }
}
