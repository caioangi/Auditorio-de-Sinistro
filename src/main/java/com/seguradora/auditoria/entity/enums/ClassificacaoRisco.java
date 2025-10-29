package com.seguradora.auditoria.entity.enums;

public enum ClassificacaoRisco {
    SEGURO("Seguro", 1),
    ATENCAO("Atenção", 2),
    RISCO("Risco", 3);

    private final String descricao;
    private final int nivel;

    ClassificacaoRisco(String descricao, int nivel) {
        this.descricao = descricao;
        this.nivel = nivel;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getNivel() {
        return nivel;
    }
}