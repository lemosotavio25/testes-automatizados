package br.com.fiap.ecoservice.dto;

public record TokenDTO(String token) {
    // DTO para o token JWT
    // Não precisa de anotações adicionais
    // pois o Spring já faz a conversão automática
    // dos parâmetros da requisição para o objeto
    // e o retorno é feito automaticamente pelo Spring
    // com base no objeto retornado pelo controller
}
