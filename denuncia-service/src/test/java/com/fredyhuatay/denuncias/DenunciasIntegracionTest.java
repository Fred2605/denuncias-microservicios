package com.fredyhuatay.denuncias;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** El servicio completo, con base H2: registrar, consultar, corregir y eliminar. */
@SpringBootTest
@AutoConfigureMockMvc
class DenunciasIntegracionTest {

    @Autowired
    MockMvc mvc;

    @Test
    void cicloCompletoDeUnaDenuncia() throws Exception {
        String respuesta = mvc.perform(post("/denuncias").contentType(MediaType.APPLICATION_JSON).content("""
                        {"dni": "70112233", "fecha": "2026-12-10", "titulo": "  Poste caído  ",
                         "direccion": "Jr. Elías Aguirre 450, Chiclayo", "descripcion": ""}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Poste caído"))
                .andExpect(jsonPath("$.descripcion").doesNotExist())
                .andExpect(jsonPath("$.creadaEn", notNullValue()))
                .andReturn().getResponse().getHeader("Location");
        String ruta = respuesta.substring(respuesta.indexOf("/denuncias/"));

        mvc.perform(get("/denuncias").param("dni", "70112233"))
                .andExpect(jsonPath("$.length()").value(1));

        mvc.perform(put(ruta).contentType(MediaType.APPLICATION_JSON).content("""
                        {"dni": "70112233", "fecha": "2026-12-10", "titulo": "Poste caído sobre la vereda",
                         "direccion": "Jr. Elías Aguirre 450, Chiclayo"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Poste caído sobre la vereda"))
                .andExpect(jsonPath("$.actualizadaEn", notNullValue()));

        mvc.perform(delete(ruta)).andExpect(status().isNoContent());
        mvc.perform(get(ruta)).andExpect(status().isNotFound());
    }

    /** Las cabeceras son las que agrega el gateway al quitar el prefijo /api. */
    @Test
    void detrasDelGatewayLaDireccionApuntaALaRutaPublica() throws Exception {
        mvc.perform(post("/denuncias").contentType(MediaType.APPLICATION_JSON)
                        .header("X-Forwarded-Proto", "http")
                        .header("X-Forwarded-Host", "localhost:8080")
                        .header("X-Forwarded-Prefix", "/api")
                        .content("""
                                {"dni": "70998877", "fecha": "2026-12-10", "titulo": "Semáforo apagado",
                                 "direccion": "Av. Bolognesi y Av. Grau, Chiclayo"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("http://localhost:8080/api/denuncias/\\d+")));
    }
}
