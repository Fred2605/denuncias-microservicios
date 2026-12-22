package com.fredyhuatay.denuncias.web;

import com.fredyhuatay.denuncias.dominio.Denuncia;
import com.fredyhuatay.denuncias.servicio.DatosDenuncia;
import com.fredyhuatay.denuncias.servicio.DenunciaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/denuncias")
public class DenunciaController {

    private final DenunciaService servicio;

    public DenunciaController(DenunciaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public List<DenunciaResponse> listar(@RequestParam(required = false) String dni) {
        return servicio.listar(dni).stream().map(DenunciaResponse::de).toList();
    }

    @GetMapping("/{id}")
    public DenunciaResponse buscar(@PathVariable Long id) {
        return DenunciaResponse.de(servicio.buscar(id));
    }

    @PostMapping
    public ResponseEntity<DenunciaResponse> registrar(
            @Valid @RequestBody DatosDenuncia datos, UriComponentsBuilder uri) {
        Denuncia denuncia = servicio.registrar(datos);
        return ResponseEntity
                .created(uri.path("/denuncias/{id}").buildAndExpand(denuncia.getId()).toUri())
                .body(DenunciaResponse.de(denuncia));
    }

    @PutMapping("/{id}")
    public DenunciaResponse actualizar(@PathVariable Long id, @Valid @RequestBody DatosDenuncia datos) {
        return DenunciaResponse.de(servicio.actualizar(id, datos));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        servicio.eliminar(id);
    }
}
