package com.seguradora.auditoria.repository;

import com.seguradora.auditoria.entity.Apolice;
import com.seguradora.auditoria.entity.enums.StatusApolice;
import com.seguradora.auditoria.entity.enums.TipoPlano;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ApoliceRepository extends JpaRepository<Apolice, Long> {

    Optional<Apolice> findByNumero(String numero);
    
    boolean existsByNumero(String numero);
    
    List<Apolice> findByStatus(StatusApolice status);
    
    List<Apolice> findByTipoPlano(TipoPlano tipoPlano);
    
    List<Apolice> findBySeguradoDocumento(String documento);
    
    @Query("SELECT a FROM Apolice a WHERE a.vigenciaFim < :data")
    List<Apolice> findVencidas(@Param("data") LocalDate data);
    
    @Query("SELECT a FROM Apolice a WHERE a.status = 'ATIVA' AND " +
           "a.vigenciaInicio <= :data AND a.vigenciaFim >= :data")
    List<Apolice> findVigentes(@Param("data") LocalDate data);
    
    @Query("SELECT a FROM Apolice a WHERE a.vigenciaFim BETWEEN :dataInicio AND :dataFim")
    List<Apolice> findVencendoEntre(@Param("dataInicio") LocalDate dataInicio, 
                                   @Param("dataFim") LocalDate dataFim);
    
    @Query("SELECT a FROM Apolice a WHERE " +
           "LOWER(a.seguradoNome) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(a.numero) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "a.seguradoDocumento LIKE CONCAT('%', :termo, '%')")
    List<Apolice> buscarPorTermo(@Param("termo") String termo);
    
    @Query("SELECT COUNT(a) FROM Apolice a WHERE a.status = :status")
    Long countByStatus(@Param("status") StatusApolice status);
    
    @Query("SELECT COUNT(a) FROM Apolice a WHERE a.tipoPlano = :tipoPlano")
    Long countByTipoPlano(@Param("tipoPlano") TipoPlano tipoPlano);
}