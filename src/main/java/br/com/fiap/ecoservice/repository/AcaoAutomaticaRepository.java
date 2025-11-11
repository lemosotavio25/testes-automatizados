package br.com.fiap.ecoservice.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.fiap.ecoservice.model.AcaoAutomatica;

@Repository
public interface AcaoAutomaticaRepository extends JpaRepository<AcaoAutomatica, Long> {
    
    List<AcaoAutomatica> findByEquipamentoId(Long equipamentoId);
    
    List<AcaoAutomatica> findByDataAcaoBetween(LocalDateTime inicio, LocalDateTime fim);
    
    List<AcaoAutomatica> findByTipoAcao(String tipoAcao);
    
    List<AcaoAutomatica> findByEquipamentoIdAndTipoAcao(Long equipamentoId, String tipoAcao);
}