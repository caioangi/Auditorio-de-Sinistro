package com.seguradora.auditoria.rules.general;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.rules.RuleResult;
import com.seguradora.auditoria.rules.SinistroRule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ValorElevadoRule implements SinistroRule {

    private static final BigDecimal VALOR_ALTO = new BigDecimal("50000.00");
    private static final BigDecimal VALOR_MUITO_ALTO = new BigDecimal("100000.00");
    private static final BigDecimal VALOR_CRITICO = new BigDecimal("500000.00");

    @Override
    public RuleResult apply(Sinistro sinistro) {
        BigDecimal valorEstimado = sinistro.getValorEstimado();
        
        if (valorEstimado.compareTo(VALOR_CRITICO) >= 0) {
            return RuleResult.risk(getRuleName(), 
                String.format("Valor crítico: R$ %,.2f - Requer análise especial", valorEstimado), 70);
        }
        
        if (valorEstimado.compareTo(VALOR_MUITO_ALTO) >= 0) {
            return RuleResult.warning(getRuleName(), 
                String.format("Valor muito alto: R$ %,.2f - Requer atenção", valorEstimado), 50);
        }
        
        if (valorEstimado.compareTo(VALOR_ALTO) >= 0) {
            return RuleResult.warning(getRuleName(), 
                String.format("Valor alto: R$ %,.2f - Verificar documentação", valorEstimado), 30);
        }

        return RuleResult.pass(getRuleName());
    }

    @Override
    public String getRuleName() {
        return "VALOR_ELEVADO";
    }

    @Override
    public String getDescription() {
        return "Verifica se o valor do sinistro é elevado e requer atenção especial";
    }

    @Override
    public int getPriority() {
        return 70;
    }
}