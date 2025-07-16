package com.huatay.denunciaservice.controller;

import com.huatay.denunciaservice.entity.Denuncia;
import com.huatay.denunciaservice.service.DenunciaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/denuncias") // Define el prefijo de la URL para las denuncias
public class DenunciaController {

    @Autowired
    private DenunciaService denunciaService;

    // Registrar una nueva denuncia
    @PostMapping
    public ResponseEntity<Denuncia> createDenuncia(@RequestBody Denuncia denuncia) {
        Denuncia savedDenuncia = denunciaService.saveDenuncia(denuncia);
        return new ResponseEntity<>(savedDenuncia, HttpStatus.CREATED);
    }

    // Obtener una denuncia por su ID
    @GetMapping("/{id}")
    public ResponseEntity<Denuncia> getDenuncia(@PathVariable Long id) {
        Optional<Denuncia> denuncia = denunciaService.getDenuncia(id);
        return denuncia.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Obtener todas las denuncias
    @GetMapping
    public List<Denuncia> getAllDenuncias() {
        return denunciaService.getAllDenuncias();
    }

    // Eliminar una denuncia por su ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDenuncia(@PathVariable Long id) {
        denunciaService.deleteDenuncia(id);
        return ResponseEntity.noContent().build();
    }
}
