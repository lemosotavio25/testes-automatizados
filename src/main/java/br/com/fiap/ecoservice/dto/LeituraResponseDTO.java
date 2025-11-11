package br.com.fiap.ecoservice.dto;

import br.com.fiap.ecoservice.model.Leitura;
import java.time.LocalDateTime;

public record LeituraResponseDTO(
    Long id,
    Long equipamentoId,
    String equipamentoNome,
    LocalDateTime timestamp,
    Integer consumoWatts,
    Boolean excedeLimite
) {
    public LeituraResponseDTO(Leitura leitura) {
        this(
            leitura.getId(),
            leitura.getEquipamento().getId(),
            leitura.getEquipamento().getNome(),
            leitura.getTimestamp(),
            leitura.getConsumoWatts(),
            leitura.getConsumoWatts() > leitura.getEquipamento().getLimiteEnergia()
        );
    }
}