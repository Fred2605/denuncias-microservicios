package com.fredyhuatay.denuncias.repositorio;

import com.fredyhuatay.denuncias.dominio.Denuncia;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class DenunciaRepositoryTest {

    @Autowired
    DenunciaRepository repositorio;

    private Denuncia guardar(String dni, LocalDate fecha, String titulo) {
        return repositorio.saveAndFlush(new Denuncia(dni, fecha, titulo, "Calle Real 300, Lambayeque", null));
    }

    @Test
    void alGuardarAnotaCuandoSeRegistro() {
        Denuncia d = guardar("45678912", LocalDate.of(2026, 11, 3), "Ruidos molestos");

        assertThat(d.getId()).isNotNull();
        assertThat(d.getCreadaEn()).isNotNull();
        assertThat(d.getActualizadaEn()).isNull();
    }

    @Test
    void filtraPorDniDeLaMasRecienteALaMasAntigua() {
        guardar("45678912", LocalDate.of(2026, 10, 1), "Primera");
        guardar("11112222", LocalDate.of(2026, 12, 1), "De otra persona");
        guardar("45678912", LocalDate.of(2026, 12, 5), "Segunda");

        assertThat(repositorio.findByDniOrderByFechaDescIdDesc("45678912"))
                .extracting(Denuncia::getTitulo)
                .containsExactly("Segunda", "Primera");
        assertThat(repositorio.findAllByOrderByFechaDescIdDesc())
                .extracting(Denuncia::getTitulo)
                .containsExactly("Segunda", "De otra persona", "Primera");
    }
}
