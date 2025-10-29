package com.seguradora.auditoria.dto.sinistro;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.entity.enums.StatusSinistro;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class SinistroResponse {

    private Long id;
    private String numero;
    private String numeroApolice;
    private String seguradoNome;
    private LocalDate dataSinistro;
    private LocalDateTime dataRegistro;
    private String localSinistro;
    private String descricao;
    private BigDecimal valorEstimado;
    private BigDecimal valorAprovado;
    private StatusSinistro status;
    private ClassificacaoRisco classificacaoRisco;
    private Integer scoreRisco;
    private String motivoClassificacao;
    private String usuarioRegistroNome;
    private String usuarioAnaliseNome;
    private LocalDateTime dataAnalise;
    private String observacoesAnalise;
    private String documentosAnexos;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructors
    public SinistroResponse() {}

    public SinistroResponse(Sinistro sinistro) {
        this.id = sinistro.getId();
        this.numero = sinistro.getNumero();
        this.numeroApolice = sinistro.getApolice().getNumero();
        this.seguradoNome = sinistro.getApolice().getSeguradoNome();
        this.dataSinistro = sinistro.getDataSinistro();
        this.dataRegistro = sinistro.getDataRegistro();
        this.localSinistro = sinistro.getLocalSinistro();
        this.descricao = sinistro.getDescricao();
        this.valorEstimado = sinistro.getValorEstimado();
        this.valorAprovado = sinistro.getValorAprovado();
        this.status = sinistro.getStatus();
        this.classificacaoRisco = sinistro.getClassificacaoRisco();
        this.scoreRisco = sinistro.getScoreRisco();
        this.motivoClassificacao = sinistro.getMotivoClassificacao();
        this.usuarioRegistroNome = sinistro.getUsuarioRegistro() != null ? 
            sinistro.getUsuarioRegistro().getNome() : null;
        this.usuarioAnaliseNome = sinistro.getUsuarioAnalise() != null ? 
            sinistro.getUsuarioAnalise().getNome() : null;
        this.dataAnalise = sinistro.getDataAnalise();
        this.observacoesAnalise = sinistro.getObservacoesAnalise();
        this.documentosAnexos = sinistro.getDocumentosAnexos();
        this.createdAt = sinistro.getCreatedAt();
        this.updatedAt = sinistro.getUpdatedAt();
    }

    // Static factory method
    public static SinistroResponse from(Sinistro sinistro) {
        return new SinistroResponse(sinistro);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getNumeroApolice() {
        return numeroApolice;
    }

    public void setNumeroApolice(String numeroApolice) {
        this.numeroApolice = numeroApolice;
    }

    public String getSeguradoNome() {
        return seguradoNome;
    }

    public void setSeguradoNome(String seguradoNome) {
        this.seguradoNome = seguradoNome;
    }

    public LocalDate getDataSinistro() {
        return dataSinistro;
    }

    public void setDataSinistro(LocalDate dataSinistro) {
        this.dataSinistro = dataSinistro;
    }

    public LocalDateTime getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDateTime dataRegistro) {
        this.dataRegistro = dataRegistro;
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

    public BigDecimal getValorAprovado() {
        return valorAprovado;
    }

    public void setValorAprovado(BigDecimal valorAprovado) {
        this.valorAprovado = valorAprovado;
    }

    public StatusSinistro getStatus() {
        return status;
    }

    public void setStatus(StatusSinistro status) {
        this.status = status;
    }

    public ClassificacaoRisco getClassificacaoRisco() {
        return classificacaoRisco;
    }

    public void setClassificacaoRisco(ClassificacaoRisco classificacaoRisco) {
        this.classificacaoRisco = classificacaoRisco;
    }

    public Integer getScoreRisco() {
        return scoreRisco;
    }

    public void setScoreRisco(Integer scoreRisco) {
        this.scoreRisco = scoreRisco;
    }

    public String getMotivoClassificacao() {
        return motivoClassificacao;
    }

    public void setMotivoClassificacao(String motivoClassificacao) {
        this.motivoClassificacao = motivoClassificacao;
    }

    public String getUsuarioRegistroNome() {
        return usuarioRegistroNome;
    }

    public void setUsuarioRegistroNome(String usuarioRegistroNome) {
        this.usuarioRegistroNome = usuarioRegistroNome;
    }

    public String getUsuarioAnaliseNome() {
        return usuarioAnaliseNome;
    }

    public void setUsuarioAnaliseNome(String usuarioAnaliseNome) {
        this.usuarioAnaliseNome = usuarioAnaliseNome;
    }

    public LocalDateTime getDataAnalise() {
        return dataAnalise;
    }

    public void setDataAnalise(LocalDateTime dataAnalise) {
        this.dataAnalise = dataAnalise;
    }

    public String getObservacoesAnalise() {
        return observacoesAnalise;
    }

    public void setObservacoesAnalise(String observacoesAnalise) {
        this.observacoesAnalise = observacoesAnalise;
    }

    public String getDocumentosAnexos() {
        return documentosAnexos;
    }

    public void setDocumentosAnexos(String documentosAnexos) {
        this.documentosAnexos = documentosAnexos;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}