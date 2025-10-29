package com.seguradora.auditoria.dto.sinistro;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SinistroRequest {

    @NotBlank(message = "Número da apólice é obrigatório")
    private String numeroApolice;

    @NotNull(message = "Data do sinistro é obrigatória")
    @PastOrPresent(message = "Data do sinistro não pode ser futura")
    private LocalDate dataSinistro;

    @NotBlank(message = "Local do sinistro é obrigatório")
    @Size(min = 5, max = 200, message = "Local deve ter entre 5 e 200 caracteres")
    private String localSinistro;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 10, max = 1000, message = "Descrição deve ter entre 10 e 1000 caracteres")
    private String descricao;

    @NotNull(message = "Valor estimado é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor estimado deve ser maior que zero")
    private BigDecimal valorEstimado;

    private String documentosAnexos;

    // Constructors
    public SinistroRequest() {}

    public SinistroRequest(String numeroApolice, LocalDate dataSinistro, String localSinistro, 
                          String descricao, BigDecimal valorEstimado) {
        this.numeroApolice = numeroApolice;
        this.dataSinistro = dataSinistro;
        this.localSinistro = localSinistro;
        this.descricao = descricao;
        this.valorEstimado = valorEstimado;
    }

    // Getters and Setters
    public String getNumeroApolice() {
        return numeroApolice;
    }

    public void setNumeroApolice(String numeroApolice) {
        this.numeroApolice = numeroApolice;
    }

    public LocalDate getDataSinistro() {
        return dataSinistro;
    }

    public void setDataSinistro(LocalDate dataSinistro) {
        this.dataSinistro = dataSinistro;
    }

    public String getLocalSinistro() {
        return localSinistro;
    }

    public void setLocalSinistro(String localSinistro) {
        this.localSinistro = localSinistro;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getValorEstimado() {
        return valorEstimado;
    }

    public void setValorEstimado(BigDecimal valorEstimado) {
        this.valorEstimado = valorEstimado;
    }

    public String getDocumentosAnexos() {
        return documentosAnexos;
    }

    public void setDocumentosAnexos(String documentosAnexos) {
        this.documentosAnexos = documentosAnexos;
    }
}