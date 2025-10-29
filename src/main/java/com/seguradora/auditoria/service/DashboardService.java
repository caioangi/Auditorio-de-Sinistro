package com.seguradora.auditoria.service;

import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.entity.enums.StatusApolice;
import com.seguradora.auditoria.entity.enums.StatusSinistro;
import com.seguradora.auditoria.entity.enums.TipoPlano;
import com.seguradora.auditoria.repository.ApoliceRepository;
import com.seguradora.auditoria.repository.SinistroRepository;
import com.seguradora.auditoria.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private SinistroRepository sinistroRepository;

    @Autowired
    private ApoliceRepository apoliceRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboard = new HashMap<>();

        // Sinistros metrics
        dashboard.put("totalSinistros", sinistroRepository.count());
        dashboard.put("sinistrosRegistrados", sinistroRepository.countByStatus(StatusSinistro.REGISTRADO));
        dashboard.put("sinistrosEmAnalise", sinistroRepository.countByStatus(StatusSinistro.EM_ANALISE));
        dashboard.put("sinistrosAprovados", sinistroRepository.countByStatus(StatusSinistro.APROVADO));
        dashboard.put("sinistrosReprovados", sinistroRepository.countByStatus(StatusSinistro.REPROVADO));

        // Risk classification metrics
        dashboard.put("sinistrosSeguro", sinistroRepository.countByClassificacaoRisco(ClassificacaoRisco.SEGURO));
        dashboard.put("sinistrosAtencao", sinistroRepository.countByClassificacaoRisco(ClassificacaoRisco.ATENCAO));
        dashboard.put("sinistrosRisco", sinistroRepository.countByClassificacaoRisco(ClassificacaoRisco.RISCO));

        // Financial metrics
        BigDecimal valorTotalAprovado = sinistroRepository.sumValorAprovado();
        BigDecimal valorTotalEstimado = sinistroRepository.sumValorEstimadoAprovados();
        dashboard.put("valorTotalAprovado", valorTotalAprovado != null ? valorTotalAprovado : BigDecimal.ZERO);
        dashboard.put("valorTotalEstimado", valorTotalEstimado != null ? valorTotalEstimado : BigDecimal.ZERO);

        // Average analysis time - temporarily disabled due to H2 compatibility
        // Double tempoMedioAnalise = sinistroRepository.avgTempoAnalise();
        // dashboard.put("tempoMedioAnalise", tempoMedioAnalise != null ? tempoMedioAnalise : 0.0);
        dashboard.put("tempoMedioAnalise", 0.0); // Placeholder value

        // Recent claims (last 30 days)
        LocalDateTime dataInicio = LocalDateTime.now().minusDays(30);
        dashboard.put("sinistrosRecentes", sinistroRepository.countSinistrosRecentes(dataInicio));

        // Policy metrics
        dashboard.put("totalApolices", apoliceRepository.count());
        dashboard.put("apolicesAtivas", apoliceRepository.countByStatus(StatusApolice.ATIVA));
        dashboard.put("apolicesSuspensas", apoliceRepository.countByStatus(StatusApolice.SUSPENSA));
        dashboard.put("apolicesCanceladas", apoliceRepository.countByStatus(StatusApolice.CANCELADA));

        // Plan distribution
        Map<String, Long> distribuicaoPlanos = new HashMap<>();
        for (TipoPlano plano : TipoPlano.values()) {
            distribuicaoPlanos.put(plano.name(), apoliceRepository.countByTipoPlano(plano));
        }
        dashboard.put("distribuicaoPlanos", distribuicaoPlanos);

        // User metrics
        dashboard.put("totalUsuarios", usuarioRepository.count());
        dashboard.put("usuariosAtivos", usuarioRepository.findByAtivoTrue().size());

        return dashboard;
    }

    public Map<String, Object> getSinistroMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        // Status distribution
        Map<String, Long> statusDistribution = new HashMap<>();
        for (StatusSinistro status : StatusSinistro.values()) {
            statusDistribution.put(status.name(), sinistroRepository.countByStatus(status));
        }
        metrics.put("statusDistribution", statusDistribution);

        // Risk classification distribution
        Map<String, Long> riskDistribution = new HashMap<>();
        for (ClassificacaoRisco risco : ClassificacaoRisco.values()) {
            riskDistribution.put(risco.name(), sinistroRepository.countByClassificacaoRisco(risco));
        }
        metrics.put("riskDistribution", riskDistribution);

        return metrics;
    }

    public Map<String, Object> getFinancialMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        BigDecimal valorTotalAprovado = sinistroRepository.sumValorAprovado();
        BigDecimal valorTotalEstimado = sinistroRepository.sumValorEstimadoAprovados();

        metrics.put("valorTotalAprovado", valorTotalAprovado != null ? valorTotalAprovado : BigDecimal.ZERO);
        metrics.put("valorTotalEstimado", valorTotalEstimado != null ? valorTotalEstimado : BigDecimal.ZERO);

        // Calculate savings (difference between estimated and approved)
        if (valorTotalEstimado != null && valorTotalAprovado != null) {
            BigDecimal economia = valorTotalEstimado.subtract(valorTotalAprovado);
            metrics.put("economiaGerada", economia);
            
            if (valorTotalEstimado.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal percentualEconomia = economia.divide(valorTotalEstimado, 4, BigDecimal.ROUND_HALF_UP)
                        .multiply(new BigDecimal("100"));
                metrics.put("percentualEconomia", percentualEconomia);
            }
        }

        return metrics;
    }
}