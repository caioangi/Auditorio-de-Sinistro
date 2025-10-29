package com.seguradora.auditoria.rules.general;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.repository.SinistroRepository;
import com.seguradora.auditoria.rules.RuleResult;
import com.seguradora.auditoria.rules.SinistroRule;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DuplicidadeRule implements SinistroRule {

    @Autowired
    private SinistroRepository sinistroRepository;

    @Override
    public RuleResult apply(Sinistro sinistro) {
        if (sinistro.getApolice() == null) {
            return RuleResult.pass(getRuleName());
        }

        String documento = sinistro.getApolice().getSeguradoDocumento();
        LocalDate dataSinistro = sinistro.getDataSinistro();
        
        // Check for claims in the same day
        LocalDate dataInicio = dataSinistro;
        LocalDate dataFim = dataSinistro;
        
        List<Sinistro> possiveisDuplicatas = sinistroRepository.findPossiveisDuplicatas(
            documento, dataInicio, dataFim);
        
        // Remove the current claim from the list if it exists
        possiveisDuplicatas.removeIf(s -> s.getId() != null && s.getId().equals(sinistro.getId()));
        
        if (!possiveisDuplicatas.isEmpty()) {
            return RuleResult.risk(getRuleName(), 
                String.format("Encontrados %d sinistros na mesma data para o mesmo segurado", 
                    possiveisDuplicatas.size()), 80);
        }
        
        // Check for claims in the same week
        dataInicio = dataSinistro.minusDays(7);
        dataFim = dataSinistro.plusDays(7);
        
        possiveisDuplicatas = sinistroRepository.findPossiveisDuplicatas(
            documento, dataInicio, dataFim);
        
        possiveisDuplicatas.removeIf(s -> s.getId() != null && s.getId().equals(sinistro.getId()));
        
        if (possiveisDuplicatas.size() > 2) {
            return RuleResult.warning(getRuleName(), 
                String.format("Encontrados %d sinistros na mesma semana para o mesmo segurado", 
                    possiveisDuplicatas.size()), 40);
        }
        
        // Check for claims in the same month
        dataInicio = dataSinistro.minusDays(30);
        dataFim = dataSinistro.plusDays(30);
        
        possiveisDuplicatas = sinistroRepository.findPossiveisDuplicatas(
            documento, dataInicio, dataFim);
        
        possiveisDuplicatas.removeIf(s -> s.getId() != null && s.getId().equals(sinistro.getId()));
        
        if (possiveisDuplicatas.size() > 5) {
            return RuleResult.warning(getRuleName(), 
                String.format("Encontrados %d sinistros no último mês para o mesmo segurado", 
                    possiveisDuplicatas.size()), 20);
        }

        return RuleResult.pass(getRuleName());
    }

    @Override
    public String getRuleName() {
        return "DUPLICIDADE";
    }

    @Override
    public String getDescription() {
        return "Verifica possíveis sinistros duplicados baseado em documento e data";
    }

    @Override
    public int getPriority() {
        return 90;
    }
}