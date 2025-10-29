package com.seguradora.auditoria.rules;

import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;

public class RuleResult {

    private boolean passed;
    private int score;
    private ClassificacaoRisco classificacao;
    private String message;
    private String ruleName;

    public RuleResult(boolean passed, int score, ClassificacaoRisco classificacao, String message, String ruleName) {
        this.passed = passed;
        this.score = score;
        this.classificacao = classificacao;
        this.message = message;
        this.ruleName = ruleName;
    }

    // Static factory methods
    public static RuleResult pass(String ruleName) {
        return new RuleResult(true, 0, ClassificacaoRisco.SEGURO, "Regra aprovada", ruleName);
    }

    public static RuleResult fail(String ruleName, String message, int score, ClassificacaoRisco classificacao) {
        return new RuleResult(false, score, classificacao, message, ruleName);
    }

    public static RuleResult warning(String ruleName, String message, int score) {
        return new RuleResult(false, score, ClassificacaoRisco.ATENCAO, message, ruleName);
    }

    public static RuleResult risk(String ruleName, String message, int score) {
        return new RuleResult(false, score, ClassificacaoRisco.RISCO, message, ruleName);
    }

    // Getters and Setters
    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public ClassificacaoRisco getClassificacao() {
        return classificacao;
    }

    public void setClassificacao(ClassificacaoRisco classificacao) {
        this.classificacao = classificacao;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }
}