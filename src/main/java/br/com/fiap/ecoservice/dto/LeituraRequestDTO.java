package br.com.fiap.ecoservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;

public record LeituraRequestDTO(
    @NotNull(message = "ID do equipamento é obrigatório")
    Long equipamentoId,
    
    LocalDateTime timestamp,
    
    @NotNull(message = "O consumo em watts é obrigatório")
    @Positive(message = "O consumo deve ser um valor positivo")
    Integer consumoWatts
) {}