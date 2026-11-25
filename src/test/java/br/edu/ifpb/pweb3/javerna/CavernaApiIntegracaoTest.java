package br.edu.ifpb.pweb3.javerna;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class CavernaApiIntegracaoTest {
    @Test
    void percorreCrudEValidaRespostasHttp() throws Exception {
        try (var banco = EmbeddedPostgres.start();
             var app = new SpringApplicationBuilder(JavernaApplication.class).run(
                     "--server.port=0",
                     "--spring.datasource.url=" + banco.getJdbcUrl("postgres", "postgres"),
                     "--spring.datasource.username=postgres",
                     "--spring.datasource.password=",
                     "--spring.jpa.hibernate.ddl-auto=create-drop")) {
            var web = (ServletWebServerApplicationContext) app;
            var lista = URI.create("http://localhost:" + web.getWebServer().getPort() + "/api/cavernas");
            var cliente = HttpClient.newHttpClient();
            var json = """
                    {"nomeOficial":"Gruta de Teste","codigoAmbiental":"TESTE-01",
                     "municipio":"Campina Grande","unidadeFederativa":"PB","altitude":400,
                     "extensaoConhecida":150,"dataUltimaInspecao":"2026-11-01","acessoPermitido":true,
                     "localizacao":{"latitude":-7.48,"longitude":-36.28,"datumGeodesico":"SIRGAS2000"}}
                    """;
            var criada = enviar(cliente, lista, "POST", json);
            assertEquals(201, criada.statusCode(), criada.body());
            var detalhe = URI.create(criada.headers().firstValue("Location").orElseThrow());
            assertTrue(enviar(cliente, detalhe, "GET", "").body().contains("Gruta de Teste"));
            assertTrue(enviar(cliente, lista, "GET", "").body().contains("TESTE-01"));
            assertEquals(409, enviar(cliente, lista, "POST", json).statusCode());
            var invalida = enviar(cliente, lista, "POST", "{}");
            assertEquals(400, invalida.statusCode());
            assertTrue(invalida.body().contains("nomeOficial"));
            assertEquals(200, enviar(cliente, detalhe, "PUT", json.replace("Gruta de Teste", "Gruta Nova")).statusCode());
            assertTrue(enviar(cliente, detalhe, "GET", "").body().contains("Gruta Nova"));
            assertEquals(204, enviar(cliente, detalhe, "DELETE", "").statusCode());
            assertEquals(404, enviar(cliente, detalhe, "GET", "").statusCode());
        }
    }

    private HttpResponse<String> enviar(HttpClient cliente, URI uri, String metodo, String corpo) throws Exception {
        var requisicao = HttpRequest.newBuilder(uri).header("Content-Type", "application/json")
                .method(metodo, corpo.isEmpty() ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(corpo)).build();
        return cliente.send(requisicao, HttpResponse.BodyHandlers.ofString());
    }
}
