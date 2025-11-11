package br.com.fiap.ecoservice.dto;

import java.time.LocalDateTime;

import br.com.fiap.ecoservice.model.Equipamento;

public record EquipamentoResponseDTO(
        Long id,
        String nome, 
        String localizacao,
        String status,
        Integer consumoWatts,
        LocalDateTime ultimoUso,
        Integer limiteEnergia,
        Boolean consumoExcessivo
) {
    public EquipamentoResponseDTO(Equipamento equipamento) {
        this(
            equipamento.getId(),
            equipamento.getNome(),
            equipamento.getLocalizacao(),
            equipamento.getStatus(),
            equipamento.getConsumoWatts(),
            equipamento.getUltimoUso(),
            equipamento.getLimiteEnergia(),
            equipamento.getConsumoWatts() != null && 
            equipamento.getLimiteEnergia() != null && 
            equipamento.getConsumoWatts() > equipamento.getLimiteEnergia()
        );
    }
}