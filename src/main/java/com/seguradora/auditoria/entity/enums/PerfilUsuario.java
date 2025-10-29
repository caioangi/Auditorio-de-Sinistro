package com.seguradora.auditoria.entity.enums;

public enum PerfilUsuario {
    ADMIN("Administrador"),
    BASIC("Básico");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}