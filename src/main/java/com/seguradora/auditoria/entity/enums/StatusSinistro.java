package com.seguradora.auditoria.entity.enums;

public enum StatusSinistro {
    REGISTRADO("Registrado"),
    EM_ANALISE("Em Análise"),
    APROVADO("Aprovado"),
    REPROVADO("Reprovado"),
    SUSPENSO("Suspenso");

    private final String descricao;

    StatusSinistro(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}