package com.seguradora.auditoria.repository;

import com.seguradora.auditoria.entity.HistoricoSinistro;
import com.seguradora.auditoria.entity.Sinistro;
import com.seguradora.auditoria.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface HistoricoSinistroRepository extends JpaRepository<HistoricoSinistro, Long> {

    List<HistoricoSinistro> findBySinistro(Sinistro sinistro);
    
    List<HistoricoSinistro> findByUsuario(Usuario usuario);
    
    @Query("SELECT h FROM HistoricoSinistro h WHERE h.sinistro.id = :sinistroId ORDER BY h.dataAcao DESC")
    List<HistoricoSinistro> findBySinistroIdOrderByDataAcaoDesc(@Param("sinistroId") Long sinistroId);
    
    @Query("SELECT h FROM HistoricoSinistro h WHERE h.usuario.id = :usuarioId ORDER BY h.dataAcao DESC")
    List<HistoricoSinistro> findByUsuarioIdOrderByDataAcaoDesc(@Param("usuarioId") Long usuarioId);
    
    @Query("SELECT h FROM HistoricoSinistro h WHERE h.acao = :acao")
    List<HistoricoSinistro> findByAcao(@Param("acao") String acao);
    
    @Query("SELECT h FROM HistoricoSinistro h WHERE h.dataAcao BETWEEN :dataInicio AND :dataFim")
    List<HistoricoSinistro> findByDataAcaoBetween(@Param("dataInicio") LocalDateTime dataInicio,
                                                @Param("dataFim") LocalDateTime dataFim);
    
    @Query("SELECT h FROM HistoricoSinistro h WHERE h.sinistro = :sinistro AND h.acao = :acao")
    List<HistoricoSinistro> findBySinistroAndAcao(@Param("sinistro") Sinistro sinistro, 
                                                @Param("acao") String acao);
    
    @Query("SELECT COUNT(h) FROM HistoricoSinistro h WHERE h.usuario = :usuario AND h.acao = :acao")
    Long countByUsuarioAndAcao(@Param("usuario") Usuario usuario, @Param("acao") String acao);
    
    @Query("SELECT h FROM HistoricoSinistro h WHERE " +
           "LOWER(h.descricao) LIKE LOWER(CONCAT('%', :termo, '%')) OR " +
           "LOWER(h.observacoes) LIKE LOWER(CONCAT('%', :termo, '%'))")
    List<HistoricoSinistro> buscarPorTermo(@Param("termo") String termo);
}