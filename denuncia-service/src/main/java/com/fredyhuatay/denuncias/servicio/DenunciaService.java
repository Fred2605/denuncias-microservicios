package com.fredyhuatay.denuncias.servicio;

import com.fredyhuatay.denuncias.dominio.Denuncia;
import com.fredyhuatay.denuncias.repositorio.DenunciaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DenunciaService {

    private final DenunciaRepository repositorio;

    public DenunciaService(DenunciaRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Todas las denuncias, o solo las de un DNI si se indica. */
    public List<Denuncia> listar(String dni) {
        if (dni == null || dni.isBlank()) {
            return repositorio.findAllByOrderByFechaDescIdDesc();
        }
        return repositorio.findByDniOrderByFechaDescIdDesc(dni.trim());
    }

    public Denuncia buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new DenunciaNoEncontradaException(id));
    }

    @Transactional
    public Denuncia registrar(DatosDenuncia datos) {
        Denuncia denuncia = new Denuncia(
                datos.dni(), datos.fecha(), limpiar(datos.titulo()), limpiar(datos.direccion()), limpiar(datos.descripcion()));
        return repositorio.save(denuncia);
    }

    @Transactional
    public Denuncia actualizar(Long id, DatosDenuncia datos) {
        Denuncia denuncia = buscar(id);
        denuncia.actualizar(
                datos.dni(), datos.fecha(), limpiar(datos.titulo()), limpiar(datos.direccion()), limpiar(datos.descripcion()));
        // saveAndFlush ejecuta el UPDATE ahora: así la respuesta ya trae la fecha de modificación.
        return repositorio.saveAndFlush(denuncia);
    }

    @Transactional
    public void eliminar(Long id) {
        repositorio.delete(buscar(id));
    }

    private static String limpiar(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.strip();
        return limpio.isEmpty() ? null : limpio;
    }
}
