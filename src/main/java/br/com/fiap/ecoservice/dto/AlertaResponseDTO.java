package br.com.fiap.ecoservice.dto;

import br.com.fiap.ecoservice.model.Alerta;
import java.time.LocalDateTime;

public record AlertaResponseDTO(
    Long id,
    Long equipamentoId,
    String equipamentoNome,
    String mensagem,
    String nivel,
    LocalDateTime dataAlerta
) {
    public AlertaResponseDTO(Alerta alerta) {
        this(
            alerta.getId(),
            alerta.getEquipamento().getId(),
            alerta.getEquipamento().getNome(),
            alerta.getMensagem(),
            alerta.getNivel(),
            alerta.getDataAlerta()
        );
    }
}