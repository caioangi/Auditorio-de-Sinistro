package com.seguradora.auditoria.entity;

import com.seguradora.auditoria.entity.enums.StatusSinistro;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

@Entity
@Table(name = "historico_sinistros")
public class HistoricoSinistro extends BaseEntity {

    @NotNull(message = "Sinistro é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sinistro_id", nullable = false)
    private Sinistro sinistro;

    @NotNull(message = "Usuário é obrigatório")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @NotBlank(message = "Ação é obrigatória")
    @Size(max = 100, message = "Ação deve ter no máximo 100 caracteres")
    @Column(name = "acao", nullable = false, length = 100)
    private String acao;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 5, max = 1000, message = "Descrição deve ter entre 5 e 1000 caracteres")
    @Column(name = "descricao", nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_anterior")
    private StatusSinistro statusAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_novo")
    private StatusSinistro statusNovo;

    @NotNull(message = "Data da ação é obrigatória")
    @Column(name = "data_acao", nullable = false)
    private LocalDateTime dataAcao;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @Column(name = "dados_adicionais", columnDefinition = "TEXT")
    private String dadosAdicionais;

    // Constructors
    public HistoricoSinistro() {
        this.dataAcao = LocalDateTime.now();
    }

    public HistoricoSinistro(Sinistro sinistro, Usuario usuario, String acao, String descricao) {
        this();
        this.sinistro = sinistro;
        this.usuario = usuario;
        this.acao = acao;
        this.descricao = descricao;
    }

    public HistoricoSinistro(Sinistro sinistro, Usuario usuario, String acao, String descricao,
                           StatusSinistro statusAnterior, StatusSinistro statusNovo) {
        this(sinistro, usuario, acao, descricao);
        this.statusAnterior = statusAnterior;
        this.statusNovo = statusNovo;
    }

    // Static factory methods for common actions
    public static HistoricoSinistro criarRegistro(Sinistro sinistro, Usuario usuario) {
        return new HistoricoSinistro(sinistro, usuario, "REGISTRO", 
            "Sinistro registrado no sistema", null, StatusSinistro.REGISTRADO);
    }

    public static HistoricoSinistro criarInicioAnalise(Sinistro sinistro, Usuario usuario) {
        return new HistoricoSinistro(sinistro, usuario, "INICIO_ANALISE", 
            "Análise do sinistro iniciada", StatusSinistro.REGISTRADO, StatusSinistro.EM_ANALISE);
    }

    public static HistoricoSinistro criarAprovacao(Sinistro sinistro, Usuario usuario, String observacoes) {
        HistoricoSinistro historico = new HistoricoSinistro(sinistro, usuario, "APROVACAO", 
            "Sinistro aprovado", StatusSinistro.EM_ANALISE, StatusSinistro.APROVADO);
        historico.setObservacoes(observacoes);
        return historico;
    }

    public static HistoricoSinistro criarReprovacao(Sinistro sinistro, Usuario usuario, String observacoes) {
        HistoricoSinistro historico = new HistoricoSinistro(sinistro, usuario, "REPROVACAO", 
            "Sinistro reprovado", StatusSinistro.EM_ANALISE, StatusSinistro.REPROVADO);
        historico.setObservacoes(observacoes);
        return historico;
    }

    public static HistoricoSinistro criarComentario(Sinistro sinistro, Usuario usuario, String comentario) {
        HistoricoSinistro historico = new HistoricoSinistro(sinistro, usuario, "COMENTARIO", 
            "Comentário adicionado à análise");
        historico.setObservacoes(comentario);
        return historico;
    }

    // Getters and Setters
    public Sinistro getSinistro() {
        return sinistro;
    }

    public void setSinistro(Sinistro sinistro) {
        this.sinistro = sinistro;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getAcao() {
        return acao;
    }

    public void setAcao(String acao) {
        this.acao = acao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusSinistro getStatusAnterior() {
        return statusAnterior;
    }

    public void setStatusAnterior(StatusSinistro statusAnterior) {
        this.statusAnterior = statusAnterior;
    }

    public StatusSinistro getStatusNovo() {
        return statusNovo;
    }

    public void setStatusNovo(StatusSinistro statusNovo) {
        this.statusNovo = statusNovo;
    }

    public LocalDateTime getDataAcao() {
        return dataAcao;
    }

    public void setDataAcao(LocalDateTime dataAcao) {
        this.dataAcao = dataAcao;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public String getDadosAdicionais() {
        return dadosAdicionais;
    }

    public void setDadosAdicionais(String dadosAdicionais) {
        this.dadosAdicionais = dadosAdicionais;
    }
}