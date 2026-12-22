package com.fredyhuatay.denuncias.web;

import com.fredyhuatay.denuncias.dominio.Denuncia;
import com.fredyhuatay.denuncias.servicio.DatosDenuncia;
import com.fredyhuatay.denuncias.servicio.DenunciaNoEncontradaException;
import com.fredyhuatay.denuncias.servicio.DenunciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DenunciaController.class)
class DenunciaControllerTest {

    private static final String DENUNCIA_VALIDA = """
            {"dni": "45678912", "fecha": "2026-12-01", "titulo": "Robo de celular",
             "direccion": "Av. Balta 120, Chiclayo", "descripcion": "Ocurrió a las 7 p. m."}
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    DenunciaService servicio;

    private static Denuncia denuncia(long id) {
        Denuncia d = new Denuncia("45678912", LocalDate.of(2026, 12, 1), "Robo de celular",
                "Av. Balta 120, Chiclayo", "Ocurrió a las 7 p. m.");
        ReflectionTestUtils.setField(d, "id", id);
        ReflectionTestUtils.setField(d, "creadaEn", Instant.parse("2026-12-02T15:00:00Z"));
        return d;
    }

    @Test
    void registraUnaDenunciaValidaYDevuelveSuDireccion() throws Exception {
        when(servicio.registrar(any(DatosDenuncia.class))).thenReturn(denuncia(1));

        mvc.perform(post("/denuncias").contentType(MediaType.APPLICATION_JSON).content(DENUNCIA_VALIDA))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/denuncias/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fecha").value("2026-12-01"))
                .andExpect(jsonPath("$.creadaEn").value("2026-12-02T15:00:00Z"));
    }

    @Test
    void rechazaDatosInvalidosIndicandoCadaCampo() throws Exception {
        String invalida = """
                {"dni": "1234", "fecha": "2999-01-01", "titulo": " ", "direccion": "Av. Balta 120"}
                """;

        mvc.perform(post("/denuncias").contentType(MediaType.APPLICATION_JSON).content(invalida))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Datos inválidos"))
                .andExpect(jsonPath("$.errores.dni").value("El DNI debe tener 8 dígitos"))
                .andExpect(jsonPath("$.errores.fecha").value("La fecha no puede ser futura"))
                .andExpect(jsonPath("$.errores.titulo").value("El título es obligatorio"))
                .andExpect(jsonPath("$.errores.direccion").doesNotExist());

        verify(servicio, never()).registrar(any());
    }

    @Test
    void rechazaUnJsonMalFormado() throws Exception {
        mvc.perform(post("/denuncias").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dni\": \"45678912\", \"fecha\": \"01/12/2026\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Solicitud mal formada"));
    }

    @Test
    void listaFiltrandoPorDni() throws Exception {
        when(servicio.listar("45678912")).thenReturn(List.of(denuncia(2), denuncia(1)));

        mvc.perform(get("/denuncias").param("dni", "45678912"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(2));
    }

    @Test
    void responde404SiLaDenunciaNoExiste() throws Exception {
        when(servicio.buscar(99L)).thenThrow(new DenunciaNoEncontradaException(99L));

        mvc.perform(get("/denuncias/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Denuncia no encontrada"))
                .andExpect(jsonPath("$.detail").value("No existe la denuncia 99"));
    }

    @Test
    void actualizaUnaDenuncia() throws Exception {
        when(servicio.actualizar(eq(1L), any(DatosDenuncia.class))).thenReturn(denuncia(1));

        mvc.perform(put("/denuncias/1").contentType(MediaType.APPLICATION_JSON).content(DENUNCIA_VALIDA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Robo de celular"));
    }

    @Test
    void eliminaYResponde204() throws Exception {
        mvc.perform(delete("/denuncias/1")).andExpect(status().isNoContent());
        verify(servicio).eliminar(1L);
    }

    @Test
    void eliminarUnaQueNoExisteResponde404() throws Exception {
        doThrow(new DenunciaNoEncontradaException(5L)).when(servicio).eliminar(5L);

        mvc.perform(delete("/denuncias/5")).andExpect(status().isNotFound());
    }
}
