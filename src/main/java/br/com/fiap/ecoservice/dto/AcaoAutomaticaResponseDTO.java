package br.com.fiap.ecoservice.dto;

import br.com.fiap.ecoservice.model.AcaoAutomatica;
import java.time.LocalDateTime;

public record AcaoAutomaticaResponseDTO(
    Long id,
    Long equipamentoId,
    String equipamentoNome,
    String tipoAcao,
    LocalDateTime dataAcao
) {
    public AcaoAutomaticaResponseDTO(AcaoAutomatica acao) {
        this(
            acao.getId(),
            acao.getEquipamento().getId(),
            acao.getEquipamento().getNome(),
            acao.getTipoAcao(),
            acao.getDataAcao()
        );
    }
}