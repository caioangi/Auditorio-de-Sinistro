package com.seguradora.auditoria.rules;

import com.seguradora.auditoria.entity.Apolice;
import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.entity.enums.StatusApolice;
import com.seguradora.auditoria.entity.enums.TipoPlano;
import com.seguradora.auditoria.rules.general.VigenciaApoliceRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Testes da Regra de Vigência de Apólice")
class VigenciaApoliceRuleTest {

    @InjectMocks
    private VigenciaApoliceRule vigenciaApoliceRule;

    private Sinistro sinistro;
    private Apolice apolice;

    @BeforeEach
    void setUp() {
        apolice = new Apolice();
        apolice.setNumero("AP001234");
        apolice.setVigenciaInicio(LocalDate.now().minusMonths(6));
        apolice.setVigenciaFim(LocalDate.now().plusMonths(6));
        apolice.setStatus(StatusApolice.ATIVA);
        apolice.setTipoPlano(TipoPlano.PREMIUM);
        apolice.setValorCobertura(new BigDecimal("100000.00"));

        sinistro = new Sinistro();
        sinistro.setNumero("SIN000001");
        sinistro.setDataSinistro(LocalDate.now());
        sinistro.setApolice(apolice);
        sinistro.setValorEstimado(new BigDecimal("5000.00"));
    }

    @Test
    @DisplayName("Deve aprovar quando apólice está vigente e sinistro dentro do período")
    void deveAprovarQuandoApoliceVigenteESinistroDentroPeriodo() {
        // Act
        RuleResult result = vigenciaApoliceRule.apply(sinistro);

        // Assert
        assertTrue(result.isPassed());
        assertEquals(0, result.getScore());
        assertEquals("Regra aprovada", result.getMessage());
        assertEquals("VIGENCIA_APOLICE", result.getRuleName());
    }

    @Test
    @DisplayName("Deve reprovar quando apólice não está vigente")
    void deveReprovarQuandoApoliceNaoVigente() {
        // Arrange
        apolice.setStatus(StatusApolice.CANCELADA);

        // Act
        RuleResult result = vigenciaApoliceRule.apply(sinistro);

        // Assert
        assertFalse(result.isPassed());
        assertEquals(90, result.getScore());
        assertEquals(ClassificacaoRisco.RISCO, result.getClassificacao());
        assertEquals("Apólice não estava vigente na data do sinistro", result.getMessage());
    }

    @Test
    @DisplayName("Deve reprovar quando data do sinistro é anterior ao início da vigência")
    void deveReprovarQuandoDataSinistroAnteriorInicioVigencia() {
        // Arrange
        sinistro.setDataSinistro(LocalDate.now().minusYears(1));

        // Act
        RuleResult result = vigenciaApoliceRule.apply(sinistro);

        // Assert
        assertFalse(result.isPassed());
        assertEquals(85, result.getScore());
        assertEquals(ClassificacaoRisco.RISCO, result.getClassificacao());
        assertEquals("Data do sinistro fora do período de vigência da apólice", result.getMessage());
    }

    @Test
    @DisplayName("Deve reprovar quando data do sinistro é posterior ao fim da vigência")
    void deveReprovarQuandoDataSinistroPosteriorFimVigencia() {
        // Arrange
        sinistro.setDataSinistro(LocalDate.now().plusYears(1));

        // Act
        RuleResult result = vigenciaApoliceRule.apply(sinistro);

        // Assert
        assertFalse(result.isPassed());
        assertEquals(85, result.getScore());
        assertEquals(ClassificacaoRisco.RISCO, result.getClassificacao());
        assertEquals("Data do sinistro fora do período de vigência da apólice", result.getMessage());
    }

    @Test
    @DisplayName("Deve reprovar quando apólice é nula")
    void deveReprovarQuandoApoliceNula() {
        // Arrange
        sinistro.setApolice(null);

        // Act
        RuleResult result = vigenciaApoliceRule.apply(sinistro);

        // Assert
        assertFalse(result.isPassed());
        assertEquals(100, result.getScore());
        assertEquals(ClassificacaoRisco.RISCO, result.getClassificacao());
        assertEquals("Apólice não encontrada", result.getMessage());
    }

    @Test
    @DisplayName("Deve retornar informações corretas da regra")
    void deveRetornarInformacoesCorretasDaRegra() {
        // Assert
        assertEquals("VIGENCIA_APOLICE", vigenciaApoliceRule.getRuleName());
        assertEquals("Verifica se a apólice estava vigente na data do sinistro", vigenciaApoliceRule.getDescription());
        assertEquals(100, vigenciaApoliceRule.getPriority());
    }
}