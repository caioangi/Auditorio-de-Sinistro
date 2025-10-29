package com.seguradora.auditoria.service;

import com.seguradora.auditoria.entity.Apolice;
import com.seguradora.auditoria.entity.enums.StatusApolice;
import com.seguradora.auditoria.entity.enums.TipoPlano;
import com.seguradora.auditoria.exception.ResourceNotFoundException;
import com.seguradora.auditoria.repository.ApoliceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ApoliceService {

    @Autowired
    private ApoliceRepository apoliceRepository;

    public List<Apolice> findAll() {
        return apoliceRepository.findAll();
    }

    public Apolice findById(Long id) {
        return apoliceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Apólice não encontrada com ID: " + id));
    }

    public Apolice findByNumero(String numero) {
        return apoliceRepository.findByNumero(numero)
                .orElseThrow(() -> new ResourceNotFoundException("Apólice não encontrada: " + numero));
    }

    public List<Apolice> findByStatus(StatusApolice status) {
        return apoliceRepository.findByStatus(status);
    }

    public List<Apolice> findVigentes() {
        return apoliceRepository.findVigentes(LocalDate.now());
    }

    public List<Apolice> findVencidas() {
        return apoliceRepository.findVencidas(LocalDate.now());
    }

    public List<Apolice> findBySeguradoDocumento(String documento) {
        return apoliceRepository.findBySeguradoDocumento(documento);
    }

    public List<Apolice> buscarPorTermo(String termo) {
        return apoliceRepository.buscarPorTermo(termo);
    }

    public Apolice save(Apolice apolice) {
        return apoliceRepository.save(apolice);
    }

    public void delete(Long id) {
        Apolice apolice = findById(id);
        apoliceRepository.delete(apolice);
    }

    // Statistics methods
    public Long countByStatus(StatusApolice status) {
        return apoliceRepository.countByStatus(status);
    }

    public Long countByTipoPlano(TipoPlano tipoPlano) {
        return apoliceRepository.countByTipoPlano(tipoPlano);
    }
}