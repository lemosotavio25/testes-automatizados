package br.com.fiap.ecoservice.repository;

import br.com.fiap.ecoservice.model.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EquipamentoRepository extends JpaRepository<Equipamento, Long> {
}