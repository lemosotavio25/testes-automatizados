package br.com.fiap.ecoservice.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import br.com.fiap.ecoservice.model.Alerta;

@Repository
public interface AlertaRepository extends JpaRepository<Alerta, Long> {
    
    List<Alerta> findByEquipamentoId(Long equipamentoId);
    
    List<Alerta> findByDataAlertaBetween(LocalDateTime inicio, LocalDateTime fim);
    
    List<Alerta> findByNivel(String nivel);
}