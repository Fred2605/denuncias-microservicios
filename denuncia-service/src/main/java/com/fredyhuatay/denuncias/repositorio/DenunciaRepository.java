package com.fredyhuatay.denuncias.repositorio;

import com.fredyhuatay.denuncias.dominio.Denuncia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DenunciaRepository extends JpaRepository<Denuncia, Long> {

    /** Todas, de la más reciente a la más antigua. */
    List<Denuncia> findAllByOrderByFechaDescIdDesc();

    /** Las de una persona, de la más reciente a la más antigua. */
    List<Denuncia> findByDniOrderByFechaDescIdDesc(String dni);
}
