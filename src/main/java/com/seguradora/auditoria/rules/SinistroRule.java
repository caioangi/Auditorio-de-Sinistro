package com.seguradora.auditoria.rules;

import com.seguradora.auditoria.entity.Sinistro;

public interface SinistroRule {

    /**
     * Aplica a regra ao sinistro e retorna o resultado
     * @param sinistro O sinistro a ser validado
     * @return O resultado da aplicação da regra
     */
    RuleResult apply(Sinistro sinistro);

    /**
     * Retorna o nome da regra
     * @return Nome da regra
     */
    String getRuleName();

    /**
     * Retorna a descrição da regra
     * @return Descrição da regra
     */
    String getDescription();

    /**
     * Retorna a prioridade da regra (maior valor = maior prioridade)
     * @return Prioridade da regra
     */
    int getPriority();
}