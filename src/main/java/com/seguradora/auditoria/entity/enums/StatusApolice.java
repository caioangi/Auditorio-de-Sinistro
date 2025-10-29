package com.seguradora.auditoria.entity.enums;

public enum StatusApolice {
    ATIVA("Ativa"),
    SUSPENSA("Suspensa"),
    CANCELADA("Cancelada"),
    VENCIDA("Vencida");

    private final String descricao;

    StatusApolice(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}