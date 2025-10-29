package com.seguradora.auditoria.dto.sinistro;

import com.seguradora.auditoria.entity.enums.StatusSinistro;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class AnaliseRequest {

    @NotNull(message = "Status é obrigatório")
    private StatusSinistro status;

    @DecimalMin(value = "0.01", message = "Valor aprovado deve ser maior que zero")
    private BigDecimal valorAprovado;

    @NotBlank(message = "Observações são obrigatórias")
    @Size(min = 10, max = 1000, message = "Observações devem ter entre 10 e 1000 caracteres")
    private String observacoes;

    // Constructors
    public AnaliseRequest() {}

    public AnaliseRequest(StatusSinistro status, BigDecimal valorAprovado, String observacoes) {
        this.status = status;
        this.valorAprovado = valorAprovado;
        this.observacoes = observacoes;
    }

    // Getters and Setters
    public StatusSinistro getStatus() {
        return status;
    }

    public void setStatus(StatusSinistro status) {
        this.status = status;
    }

    public BigDecimal getValorAprovado() {
        return valorAprovado;
    }

    public void setValorAprovado(BigDecimal valorAprovado) {
        this.valorAprovado = valorAprovado;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}