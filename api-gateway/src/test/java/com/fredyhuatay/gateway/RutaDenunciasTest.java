package com.fredyhuatay.gateway;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Levanta el gateway de verdad y, en lugar de Eureka, le da la dirección de un
 * servicio falso: así se comprueba la ruta, el balanceo "lb://", el StripPrefix
 * y las cabeceras X-Forwarded-* que recibe el servicio.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "eureka.client.enabled=false")
class RutaDenunciasTest {

    private static final AtomicReference<String> rutaRecibida = new AtomicReference<>();
    private static final AtomicReference<Headers> cabecerasRecibidas = new AtomicReference<>();
    private static final HttpServer servicioFalso = iniciarServicioFalso();

    private static HttpServer iniciarServicioFalso() {
        try {
            HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            servidor.createContext("/", intercambio -> {
                rutaRecibida.set(intercambio.getRequestURI().getPath());
                cabecerasRecibidas.set(intercambio.getRequestHeaders());
                byte[] cuerpo = "respuesta del servicio".getBytes(StandardCharsets.UTF_8);
                intercambio.sendResponseHeaders(200, cuerpo.length);
                try (OutputStream salida = intercambio.getResponseBody()) {
                    salida.write(cuerpo);
                }
            });
            servidor.start();
            return servidor;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Una instancia fija de denuncia-service, como si Eureka la hubiera informado. */
    @DynamicPropertySource
    static void instanciaDelServicio(DynamicPropertyRegistry registro) {
        registro.add("spring.cloud.discovery.client.simple.instances.denuncia-service[0].uri",
                () -> "http://localhost:" + servicioFalso.getAddress().getPort());
    }

    @AfterAll
    static void detenerServicioFalso() {
        servicioFalso.stop(0);
    }

    @Value("${local.server.port}")
    int puerto;

    private HttpResponse<String> pedir(String ruta) throws Exception {
        return pedir(ruta, Map.of());
    }

    private HttpResponse<String> pedir(String ruta, Map<String, String> cabeceras) throws Exception {
        try (HttpClient cliente = HttpClient.newHttpClient()) {
            HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + puerto + ruta));
            cabeceras.forEach(pedido::header);
            return cliente.send(pedido.build(), HttpResponse.BodyHandlers.ofString());
        }
    }

    @Test
    void enviaLasDenunciasAlServicioSinElPrefijoApi() throws Exception {
        HttpResponse<String> respuesta = pedir("/api/denuncias/7");

        assertThat(respuesta.statusCode()).isEqualTo(200);
        assertThat(respuesta.body()).isEqualTo("respuesta del servicio");
        assertThat(rutaRecibida.get()).isEqualTo("/denuncias/7");
    }

    @Test
    void tambienEnviaLaListaCompleta() throws Exception {
        assertThat(pedir("/api/denuncias?dni=45678912").statusCode()).isEqualTo(200);
        assertThat(rutaRecibida.get()).isEqualTo("/denuncias");
    }

    @Test
    void leDiceAlServicioLaDireccionPublicaYElPrefijoQueQuito() throws Exception {
        pedir("/api/denuncias/7");

        assertThat(cabecerasRecibidas.get().getFirst("X-Forwarded-Host")).isEqualTo("localhost:" + puerto);
        assertThat(cabecerasRecibidas.get().getFirst("X-Forwarded-Prefix")).isEqualTo("/api");
    }

    @Test
    void noAceptaCabecerasXForwardedDelCliente() throws Exception {
        pedir("/api/denuncias/7", Map.of("X-Forwarded-Host", "sitio-falso.example", "X-Forwarded-Prefix", "/falso"));

        assertThat(cabecerasRecibidas.get().getFirst("X-Forwarded-Host")).isEqualTo("localhost:" + puerto);
        assertThat(cabecerasRecibidas.get().getFirst("X-Forwarded-Prefix")).isEqualTo("/api");
    }

    @Test
    void otrasRutasNoSeEnvian() throws Exception {
        rutaRecibida.set(null);

        assertThat(pedir("/denuncias/7").statusCode()).isEqualTo(404);
        assertThat(rutaRecibida.get()).isNull();
    }
}
