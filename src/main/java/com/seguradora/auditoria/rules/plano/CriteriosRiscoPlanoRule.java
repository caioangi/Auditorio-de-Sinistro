package com.seguradora.auditoria.rules.plano;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.entity.enums.TipoPlano;
import com.seguradora.auditoria.rules.RuleResult;
import com.seguradora.auditoria.rules.SinistroRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CriteriosRiscoPlanoRule implements SinistroRule {

    @Override
    public RuleResult apply(Sinistro sinistro) {
        if (sinistro.getApolice() == null) {
            return RuleResult.pass(getRuleName());
        }

        TipoPlano tipoPlano = sinistro.getApolice().getTipoPlano();
        BigDecimal valorEstimado = sinistro.getValorEstimado();

        switch (tipoPlano) {
            case BASICO:
                return aplicarCriteriosBasico(valorEstimado);
            case INTERMEDIARIO:
                return aplicarCriteriosIntermediario(valorEstimado);
            case PREMIUM:
                return aplicarCriteriosPremium(valorEstimado);
            case EMPRESARIAL:
                return aplicarCriteriosEmpresarial(valorEstimado);
            default:
                return RuleResult.pass(getRuleName());
        }
    }

    private RuleResult aplicarCriteriosBasico(BigDecimal valor) {
        // Plano básico: valores acima de R$ 5.000 requerem atenção
        if (valor.compareTo(new BigDecimal("5000.00")) > 0) {
            return RuleResult.warning(getRuleName(), 
                "Valor elevado para plano básico - Verificar documentação", 35);
        }
        return RuleResult.pass(getRuleName());
    }

    private RuleResult aplicarCriteriosIntermediario(BigDecimal valor) {
        // Plano intermediário: valores acima de R$ 20.000 requerem atenção
        if (valor.compareTo(new BigDecimal("20000.00")) > 0) {
            return RuleResult.warning(getRuleName(), 
                "Valor elevado para plano intermediário - Análise detalhada necessária", 30);
        }
        return RuleResult.pass(getRuleName());
    }

    private RuleResult aplicarCriteriosPremium(BigDecimal valor) {
        // Plano premium: valores acima de R$ 50.000 requerem atenção
        if (valor.compareTo(new BigDecimal("50000.00")) > 0) {
            return RuleResult.warning(getRuleName(), 
                "Valor elevado para plano premium - Validar com especialista", 25);
        }
        return RuleResult.pass(getRuleName());
    }

    private RuleResult aplicarCriteriosEmpresarial(BigDecimal valor) {
        // Plano empresarial: valores acima de R$ 200.000 requerem atenção especial
        if (valor.compareTo(new BigDecimal("200000.00")) > 0) {
            return RuleResult.warning(getRuleName(), 
                "Valor elevado para plano empresarial - Análise de comitê necessária", 40);
        }
        return RuleResult.pass(getRuleName());
    }

    @Override
    public String getRuleName() {
        return "CRITERIOS_RISCO_PLANO";
    }

    @Override
    public String getDescription() {
        return "Aplica critérios específicos de risco baseados no tipo de plano da apólice";
    }

    @Override
    public int getPriority() {
        return 60;
    }
}