package com.seguradora.auditoria.entity;

import com.seguradora.auditoria.entity.enums.StatusApolice;
import com.seguradora.auditoria.entity.enums.TipoPlano;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "apolices")
public class Apolice extends BaseEntity {

    @NotBlank(message = "Número da apólice é obrigatório")
    @Size(max = 50, message = "Número da apólice deve ter no máximo 50 caracteres")
    @Column(name = "numero", nullable = false, unique = true, length = 50)
    private String numero;

    @NotBlank(message = "Nome do segurado é obrigatório")
    @Size(min = 2, max = 150, message = "Nome do segurado deve ter entre 2 e 150 caracteres")
    @Column(name = "segurado_nome", nullable = false, length = 150)
    private String seguradoNome;

    @NotBlank(message = "CPF/CNPJ do segurado é obrigatório")
    @Size(max = 20, message = "CPF/CNPJ deve ter no máximo 20 caracteres")
    @Column(name = "segurado_documento", nullable = false, length = 20)
    private String seguradoDocumento;

    @Email(message = "Email deve ter formato válido")
    @Column(name = "segurado_email", length = 150)
    private String seguradoEmail;

    @Column(name = "segurado_telefone", length = 15)
    private String seguradoTelefone;

    @NotNull(message = "Data de início da vigência é obrigatória")
    @Column(name = "vigencia_inicio", nullable = false)
    private LocalDate vigenciaInicio;

    @NotNull(message = "Data de fim da vigência é obrigatória")
    @Column(name = "vigencia_fim", nullable = false)
    private LocalDate vigenciaFim;

    @NotNull(message = "Status da apólice é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusApolice status;

    @NotNull(message = "Tipo de plano é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_plano", nullable = false)
    private TipoPlano tipoPlano;

    @NotNull(message = "Valor do prêmio é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor do prêmio deve ser maior que zero")
    @Column(name = "valor_premio", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorPremio;

    @NotNull(message = "Valor da cobertura é obrigatório")
    @DecimalMin(value = "0.01", message = "Valor da cobertura deve ser maior que zero")
    @Column(name = "valor_cobertura", nullable = false, precision = 15, scale = 2)
    private BigDecimal valorCobertura;

    @Column(name = "observacoes", columnDefinition = "TEXT")
    private String observacoes;

    @OneToMany(mappedBy = "apolice", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Sinistro> sinistros = new ArrayList<>();

    // Constructors
    public Apolice() {}

    public Apolice(String numero, String seguradoNome, String seguradoDocumento, 
                   LocalDate vigenciaInicio, LocalDate vigenciaFim, StatusApolice status,
                   TipoPlano tipoPlano, BigDecimal valorPremio, BigDecimal valorCobertura) {
        this.numero = numero;
        this.seguradoNome = seguradoNome;
        this.seguradoDocumento = seguradoDocumento;
        this.vigenciaInicio = vigenciaInicio;
        this.vigenciaFim = vigenciaFim;
        this.status = status;
        this.tipoPlano = tipoPlano;
        this.valorPremio = valorPremio;
        this.valorCobertura = valorCobertura;
    }

    // Business methods
    public boolean isVigente() {
        LocalDate hoje = LocalDate.now();
        return status == StatusApolice.ATIVA && 
               !hoje.isBefore(vigenciaInicio) && 
               !hoje.isAfter(vigenciaFim);
    }

    public boolean isVencida() {
        return LocalDate.now().isAfter(vigenciaFim);
    }

    // Getters and Setters
    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getSeguradoNome() {
        return seguradoNome;
    }

    public void setSeguradoNome(String seguradoNome) {
        this.seguradoNome = seguradoNome;
    }

    public String getSeguradoDocumento() {
        return seguradoDocumento;
    }

    public void setSeguradoDocumento(String seguradoDocumento) {
        this.seguradoDocumento = seguradoDocumento;
    }

    public String getSeguradoEmail() {
        return seguradoEmail;
    }

    public void setSeguradoEmail(String seguradoEmail) {
        this.seguradoEmail = seguradoEmail;
    }

    public String getSeguradoTelefone() {
        return seguradoTelefone;
    }

    public void setSeguradoTelefone(String seguradoTelefone) {
        this.seguradoTelefone = seguradoTelefone;
    }

    public LocalDate getVigenciaInicio() {
        return vigenciaInicio;
    }

    public void setVigenciaInicio(LocalDate vigenciaInicio) {
        this.vigenciaInicio = vigenciaInicio;
    }

    public LocalDate getVigenciaFim() {
        return vigenciaFim;
    }

    public void setVigenciaFim(LocalDate vigenciaFim) {
        this.vigenciaFim = vigenciaFim;
    }

    public StatusApolice getStatus() {
        return status;
    }

    public void setStatus(StatusApolice status) {
        this.status = status;
    }

    public TipoPlano getTipoPlano() {
        return tipoPlano;
    }

    public void setTipoPlano(TipoPlano tipoPlano) {
        this.tipoPlano = tipoPlano;
    }

    public BigDecimal getValorPremio() {
        return valorPremio;
    }

    public void setValorPremio(BigDecimal valorPremio) {
        this.valorPremio = valorPremio;
    }

    public BigDecimal getValorCobertura() {
        return valorCobertura;
    }

    public void setValorCobertura(BigDecimal valorCobertura) {
        this.valorCobertura = valorCobertura;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public List<Sinistro> getSinistros() {
        return sinistros;
    }

    public void setSinistros(List<Sinistro> sinistros) {
        this.sinistros = sinistros;
    }
}