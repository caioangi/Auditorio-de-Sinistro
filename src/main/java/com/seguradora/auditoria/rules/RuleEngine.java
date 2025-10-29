package com.seguradora.auditoria.rules;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RuleEngine {

    @Autowired
    private List<SinistroRule> rules;

    public RuleEngineResult evaluate(Sinistro sinistro) {
        List<RuleResult> results = new ArrayList<>();
        
        // Apply all rules sorted by priority (highest first)
        List<SinistroRule> sortedRules = rules.stream()
                .sorted(Comparator.comparingInt(SinistroRule::getPriority).reversed())
                .collect(Collectors.toList());
        
        for (SinistroRule rule : sortedRules) {
            try {
                RuleResult result = rule.apply(sinistro);
                results.add(result);
            } catch (Exception e) {
                // Log error and continue with other rules
                RuleResult errorResult = RuleResult.warning(rule.getRuleName(), 
                    "Erro ao aplicar regra: " + e.getMessage(), 10);
                results.add(errorResult);
            }
        }
        
        return new RuleEngineResult(results);
    }

    public static class RuleEngineResult {
        private List<RuleResult> ruleResults;
        private int totalScore;
        private ClassificacaoRisco classificacaoFinal;
        private String motivoClassificacao;

        public RuleEngineResult(List<RuleResult> ruleResults) {
            this.ruleResults = ruleResults;
            this.totalScore = calculateTotalScore();
            this.classificacaoFinal = determineClassification();
            this.motivoClassificacao = buildMotivo();
        }

        private int calculateTotalScore() {
            return ruleResults.stream()
                    .mapToInt(RuleResult::getScore)
                    .sum();
        }

        private ClassificacaoRisco determineClassification() {
            // Check if any rule resulted in RISCO
            boolean hasRisk = ruleResults.stream()
                    .anyMatch(r -> r.getClassificacao() == ClassificacaoRisco.RISCO);
            
            if (hasRisk || totalScore >= 80) {
                return ClassificacaoRisco.RISCO;
            }
            
            // Check if any rule resulted in ATENCAO or score is moderate
            boolean hasWarning = ruleResults.stream()
                    .anyMatch(r -> r.getClassificacao() == ClassificacaoRisco.ATENCAO);
            
            if (hasWarning || totalScore >= 30) {
                return ClassificacaoRisco.ATENCAO;
            }
            
            return ClassificacaoRisco.SEGURO;
        }

        private String buildMotivo() {
            List<String> motivos = ruleResults.stream()
                    .filter(r -> !r.isPassed())
                    .map(r -> r.getRuleName() + ": " + r.getMessage())
                    .collect(Collectors.toList());
            
            if (motivos.isEmpty()) {
                return "Todas as regras foram aprovadas";
            }
            
            return String.join("; ", motivos);
        }

        // Getters
        public List<RuleResult> getRuleResults() {
            return ruleResults;
        }

        public int getTotalScore() {
            return totalScore;
        }

        public ClassificacaoRisco getClassificacaoFinal() {
            return classificacaoFinal;
        }

        public String getMotivoClassificacao() {
            return motivoClassificacao;
        }
    }
}