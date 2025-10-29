package com.seguradora.auditoria.entity.enums;

import java.math.BigDecimal;

public enum TipoPlano {
    BASICO("Básico", new BigDecimal("10000.00")),
    INTERMEDIARIO("Intermediário", new BigDecimal("50000.00")),
    PREMIUM("Premium", new BigDecimal("100000.00")),
    EMPRESARIAL("Empresarial", new BigDecimal("500000.00"));

    private final String descricao;
    private final BigDecimal limiteCobertura;

    TipoPlano(String descricao, BigDecimal limiteCobertura) {
        this.descricao = descricao;
        this.limiteCobertura = limiteCobertura;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getLimiteCobertura() {
        return limiteCobertura;
    }
}