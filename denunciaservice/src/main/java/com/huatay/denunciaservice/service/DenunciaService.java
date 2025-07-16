package com.huatay.denunciaservice.service;

import com.huatay.denunciaservice.entity.Denuncia;

import java.util.List;
import java.util.Optional;

public interface DenunciaService {

    Denuncia saveDenuncia(Denuncia denuncia);

    Optional<Denuncia> getDenuncia(Long id);

    List<Denuncia> getAllDenuncias();

    void deleteDenuncia(Long id);
}
