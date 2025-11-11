package br.com.fiap.ecoservice.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import br.com.fiap.ecoservice.model.Leitura;

@Repository
public interface LeituraRepository extends JpaRepository<Leitura, Long> {
    
    List<Leitura> findByEquipamentoId(Long equipamentoId);
    
    List<Leitura> findByEquipamentoIdAndTimestampBetween(
        Long equipamentoId, 
        LocalDateTime inicio, 
        LocalDateTime fim
    );
    
    @Query("SELECT AVG(l.consumoWatts) FROM Leitura l WHERE l.equipamento.id = :equipamentoId")
    Double calcularConsumoMedio(Long equipamentoId);
    
    @Query("SELECT MAX(l.consumoWatts) FROM Leitura l WHERE l.equipamento.id = :equipamentoId")
    Integer encontrarConsumoMaximo(Long equipamentoId);
}