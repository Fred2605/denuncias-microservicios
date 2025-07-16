package com.huatay.denunciaservice.service.impl;

import com.huatay.denunciaservice.entity.Denuncia;
import com.huatay.denunciaservice.repository.DenunciaRepository;
import com.huatay.denunciaservice.service.DenunciaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DenunciaServiceImpl implements DenunciaService {

    @Autowired
    private DenunciaRepository denunciaRepository;

    @Override
    public Denuncia saveDenuncia(Denuncia denuncia) {
        return denunciaRepository.save(denuncia);
    }

    @Override
    public Optional<Denuncia> getDenuncia(Long id) {
        return denunciaRepository.findById(id);
    }

    @Override
    public List<Denuncia> getAllDenuncias() {
        return denunciaRepository.findAll();
    }

    @Override
    public void deleteDenuncia(Long id) {
        denunciaRepository.deleteById(id);
    }
}
