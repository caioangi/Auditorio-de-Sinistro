package com.seguradora.auditoria.rules.general;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.rules.RuleResult;
import com.seguradora.auditoria.rules.SinistroRule;
import org.springframework.stereotype.Component;

@Component
public class VigenciaApoliceRule implements SinistroRule {

    @Override
    public RuleResult apply(Sinistro sinistro) {
        if (sinistro.getApolice() == null) {
            return RuleResult.risk(getRuleName(), "Apólice não encontrada", 100);
        }

        if (!sinistro.getApolice().isVigente()) {
            return RuleResult.risk(getRuleName(), 
                "Apólice não estava vigente na data do sinistro", 90);
        }

        // Check if claim date is within policy period
        if (sinistro.getDataSinistro().isBefore(sinistro.getApolice().getVigenciaInicio()) ||
            sinistro.getDataSinistro().isAfter(sinistro.getApolice().getVigenciaFim())) {
            return RuleResult.risk(getRuleName(), 
                "Data do sinistro fora do período de vigência da apólice", 85);
        }

        return RuleResult.pass(getRuleName());
    }

    @Override
    public String getRuleName() {
        return "VIGENCIA_APOLICE";
    }

    @Override
    public String getDescription() {
        return "Verifica se a apólice estava vigente na data do sinistro";
    }

    @Override
    public int getPriority() {
        return 100; // Highest priority
    }
}