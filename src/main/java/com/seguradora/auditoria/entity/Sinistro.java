package com.seguradora.auditoria.entity;

import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.entity.enums.StatusSinistro;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sinistros")
public class Sinistro extends BaseEntity {

    @NotBlank(message = "Número do sinistro é obrigatório")
    @Size(max = 50, message = "Número do sinistro deve ter no máximo 50 caracteres")
    @Column(name = "numero", nullable = false, unique = true, length = 50)
    private String numero;

    @NotNull(message = "Apólice é obrigatória")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "apolice_id", nullable = false)
    private Apolice apolice;

    @NotNull(message = "Data do sinistro é obrigatória")
    @Column(name = "data_sinistro", nullable = false)
    private LocalDate dataSinistro;

    @NotNull(message = "Data/hora do registro é obrigatória")
    @Column(name = "data_registro", nullable = false)
    private LocalDateTime dataRegistro;

    @NotBlank(message = "Local do sinistro é obrigatório")
    @Size(min = 5, max = 200, message = "Local deve ter entre 5 e 200 caracteres")
    @Column(name = "local_sinistro", nullable = false, length = 200)
    private String localSinistro;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 10, max = 1000, message = "Descrição deve ter entre 10 e 1000 caracteres")
    @Column(name = "descricao", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @NotNull(message = "Valor estimado é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor estimado deve ser maior que zero")
    @Column(name = "valor_estimado", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorEstimado;

    @Column(name = "valor_aprovado", precision = 15, scale = 2)
    private BigDecimal valorAprovado;

    @NotNull(message = "Status é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusSinistro status = StatusSinistro.REGISTRADO;

    @Enumerated(EnumType.STRING)
    @Column(name = "classificacao_risco")
    private ClassificacaoRisco classificacaoRisco;

    @Column(name = "score_risco")
    private Integer scoreRisco = 0;

    @Column(name = "motivo_classificacao", columnDefinition = "TEXT")
    private String motivoClassificacao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_registro_id")
    private Usuario usuarioRegistro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_analise_id")
    private Usuario usuarioAnalise;

    @Column(name = "data_analise")
    private LocalDateTime dataAnalise;

    @Column(name = "observacoes_analise", columnDefinition = "TEXT")
    private String observacoesAnalise;

    @Column(name = "documentos_anexos", columnDefinition = "TEXT")
    private String documentosAnexos;

    @OneToMany(mappedBy = "sinistro", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<HistoricoSinistro> historicos = new ArrayList<>();

    // Constructors
    public Sinistro() {
        this.dataRegistro = LocalDateTime.now();
    }

    public Sinistro(String numero, Apolice apolice, LocalDate dataSinistro, 
                    String localSinistro, String descricao, BigDecimal valorEstimado,
                    Usuario usuarioRegistro) {
        this();
        this.numero = numero;
        this.apolice = apolice;
        this.dataSinistro = dataSinistro;
        this.localSinistro = localSinistro;
        this.descricao = descricao;
        this.valorEstimado = valorEstimado;
        this.usuarioRegistro = usuarioRegistro;
    }

    // Business methods
    public boolean isPodeSerAnalisado() {
        return status == StatusSinistro.REGISTRADO || status == StatusSinistro.EM_ANALISE;
    }

    public boolean isFinalizado() {
        return status == StatusSinistro.APROVADO || status == StatusSinistro.REPROVADO;
    }

    public void iniciarAnalise(Usuario analista) {
        this.status = StatusSinistro.EM_ANALISE;
        this.usuarioAnalise = analista;
        this.dataAnalise = LocalDateTime.now();
    }

    public void aprovar(BigDecimal valorAprovado, String observacoes) {
        this.status = StatusSinistro.APROVADO;
        this.valorAprovado = valorAprovado;
        this.observacoesAnalise = observacoes;
        this.dataAnalise = LocalDateTime.now();
    }

    public void reprovar(String observacoes) {
        this.status = StatusSinistro.REPROVADO;
        this.observacoesAnalise = observacoes;
        this.dataAnalise = LocalDateTime.now();
    }

    // Getters and Setters
    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public Apolice getApolice() {
        return apolice;
    }

    public void setApolice(Apolice apolice) {
        this.apolice = apolice;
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

    public Usuario getUsuarioRegistro() {
        return usuarioRegistro;
    }

    public void setUsuarioRegistro(Usuario usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }

    public Usuario getUsuarioAnalise() {
        return usuarioAnalise;
    }

    public void setUsuarioAnalise(Usuario usuarioAnalise) {
        this.usuarioAnalise = usuarioAnalise;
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

    public List<HistoricoSinistro> getHistoricos() {
        return historicos;
    }

    public void setHistoricos(List<HistoricoSinistro> historicos) {
        this.historicos = historicos;
    }
}