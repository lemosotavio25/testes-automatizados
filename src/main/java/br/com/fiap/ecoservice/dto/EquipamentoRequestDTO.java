package br.com.fiap.ecoservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record EquipamentoRequestDTO(
        @NotBlank(message = "Nome do equipamento é obrigatório")
        String nome,
        
        String localizacao,
        
        String status,
        
        @Positive(message = "O consumo deve ser um valor positivo")
        Integer consumoWatts,
        
        @NotNull(message = "Limite de energia é obrigatório")
        @Positive(message = "O limite de energia deve ser um valor positivo")
        Integer limiteEnergia
) {}