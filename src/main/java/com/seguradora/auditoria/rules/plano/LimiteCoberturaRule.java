package com.seguradora.auditoria.rules.plano;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.rules.RuleResult;
import com.seguradora.auditoria.rules.SinistroRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class LimiteCoberturaRule implements SinistroRule {

    @Override
    public RuleResult apply(Sinistro sinistro) {
        if (sinistro.getApolice() == null) {
            return RuleResult.risk(getRuleName(), "Apólice não encontrada", 100);
        }

        BigDecimal valorEstimado = sinistro.getValorEstimado();
        BigDecimal limiteCobertura = sinistro.getApolice().getValorCobertura();
        BigDecimal limitePlano = sinistro.getApolice().getTipoPlano().getLimiteCobertura();

        // Check against policy coverage limit
        if (valorEstimado.compareTo(limiteCobertura) > 0) {
            return RuleResult.risk(getRuleName(), 
                String.format("Valor excede limite da apólice: R$ %,.2f > R$ %,.2f", 
                    valorEstimado, limiteCobertura), 85);
        }

        // Check against plan coverage limit
        if (valorEstimado.compareTo(limitePlano) > 0) {
            return RuleResult.risk(getRuleName(), 
                String.format("Valor excede limite do plano %s: R$ %,.2f > R$ %,.2f", 
                    sinistro.getApolice().getTipoPlano().getDescricao(),
                    valorEstimado, limitePlano), 80);
        }

        // Warning if value is close to limit (80% or more)
        BigDecimal percentualLimite = valorEstimado.divide(limiteCobertura, 4, BigDecimal.ROUND_HALF_UP);
        if (percentualLimite.compareTo(new BigDecimal("0.8")) >= 0) {
            return RuleResult.warning(getRuleName(), 
                String.format("Valor próximo ao limite da cobertura: %.1f%% do limite", 
                    percentualLimite.multiply(new BigDecimal("100"))), 25);
        }

        return RuleResult.pass(getRuleName());
    }

    @Override
    public String getRuleName() {
        return "LIMITE_COBERTURA";
    }

    @Override
    public String getDescription() {
        return "Verifica se o valor está dentro dos limites de cobertura da apólice e do plano";
    }

    @Override
    public int getPriority() {
        return 95;
    }
}