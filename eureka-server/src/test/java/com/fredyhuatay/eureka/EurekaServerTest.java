package com.fredyhuatay.eureka;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class EurekaServerTest {

    @Value("${local.server.port}")
    int puerto;

    private HttpResponse<String> pedir(String ruta) throws Exception {
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            HttpRequest pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta))
                    .header("Accept", "application/json")
                    .build();
            return cliente.send(pedido, HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test
    void atiendeElRegistroDeServicios() throws Exception {
        HttpResponse<String> respuesta = pedir("/eureka/apps");

        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.body()).contains("\"applications\"");
    }

    @Test
    void informaQueEstaEnPie() throws Exception {
        HttpResponse<String> respuesta = pedir("/actuator/health");

        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.body()).contains("\"UP\"");
    }
}
