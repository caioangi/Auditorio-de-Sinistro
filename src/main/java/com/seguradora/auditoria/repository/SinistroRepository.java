package com.seguradora.auditoria.repository;

import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.Usuario;
import com.seguradora.auditoria.entity.enums.ClassificacaoRisco;
import com.seguradora.auditoria.entity.enums.StatusSinistro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SinistroRepository extends JpaRepository<Sinistro, Long> {

    Optional<Sinistro> findByNumero(String numero);
    
    boolean existsByNumero(String numero);
    
    List<Sinistro> findByStatus(StatusSinistro status);
    
    List<Sinistro> findByClassificacaoRisco(ClassificacaoRisco classificacao);
    
    List<Sinistro> findByUsuarioRegistro(Usuario usuario);
    
    List<Sinistro> findByUsuarioAnalise(Usuario usuario);
    
    @Query("SELECT s FROM Sinistro s WHERE s.apolice.id = :apoliceId")
    List<Sinistro> findByApoliceId(@Param("apoliceId") Long apoliceId);
    
    @Query("SELECT s FROM Sinistro s WHERE s.dataSinistro BETWEEN :dataInicio AND :dataFim")
    List<Sinistro> findByDataSinistroBetween(@Param("dataInicio") LocalDate dataInicio, 
                                           @Param("dataFim") LocalDate dataFim);
    
    @Query("SELECT s FROM Sinistro s WHERE s.dataRegistro BETWEEN :dataInicio AND :dataFim")
    List<Sinistro> findByDataRegistroBetween(@Param("dataInicio") LocalDateTime dataInicio, 
                                           @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT s FROM Sinistro s WHERE s.valorEstimado >= :valorMinimo")
    List<Sinistro> findByValorEstimadoGreaterThanEqual(@Param("valorMinimo") BigDecimal valorMinimo);
    
    @Query("SELECT s FROM Sinistro s WHERE s.scoreRisco >= :scoreMinimo")
    List<Sinistro> findByScoreRiscoGreaterThanEqual(@Param("scoreMinimo") Integer scoreMinimo);
    
    @Query("SELECT s FROM Sinistro s WHERE " +
           "LOWER(s.numero) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(s.localSinistro) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(s.descricao) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<Sinistro> buscarPorTermo(@Param("termo") String termo);
    
    // Queries para relatórios e dashboard
    @Query("SELECT COUNT(s) FROM Sinistro s WHERE s.status = :status")
    Long countByStatus(@Param("status") StatusSinistro status);
    
    @Query("SELECT COUNT(s) FROM Sinistro s WHERE s.classificacaoRisco = :classificacao")
    Long countByClassificacaoRisco(@Param("classificacao") ClassificacaoRisco classificacao);
    
    @Query("SELECT SUM(s.valorAprovado) FROM Sinistro s WHERE s.status = 'APROVADO'")
    BigDecimal sumValorAprovado();
    
    @Query("SELECT SUM(s.valorEstimado) FROM Sinistro s WHERE s.status = 'APROVADO'")
    BigDecimal sumValorEstimadoAprovados();
    
    // Temporarily disabled due to H2 compatibility issues
    // @Query("SELECT AVG(DATEDIFF('DAY', s.dataRegistro, s.dataAnalise)) FROM Sinistro s WHERE s.dataAnalise IS NOT NULL")
    // Double avgTempoAnalise();
    
    @Query("SELECT s FROM Sinistro s WHERE s.apolice.seguradoDocumento = :documento " +
           "AND s.dataSinistro BETWEEN :dataInicio AND :dataFim")
    List<Sinistro> findPossiveisDuplicatas(@Param("documento") String documento,
                                         @Param("dataInicio") LocalDate dataInicio,
                                         @Param("dataFim") LocalDate dataFim);
    
    @Query("SELECT s FROM Sinistro s WHERE s.status IN ('REGISTRADO', 'EM_ANALISE') " +
           "ORDER BY s.classificacaoRisco DESC, s.scoreRisco DESC, s.dataRegistro ASC")
    List<Sinistro> findPendentesOrdenadosPorPrioridade();
    
    @Query("SELECT COUNT(s) FROM Sinistro s WHERE s.dataRegistro >= :dataInicio")
    Long countSinistrosRecentes(@Param("dataInicio") LocalDateTime dataInicio);
}