-- Equipamentos
CREATE TABLE power_equipamentos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    localizacao VARCHAR(150),
    status VARCHAR(20) DEFAULT 'LIGADO',
    consumo_watts DECIMAL,
    ultimo_uso TIMESTAMP,
    limite_energia DECIMAL NOT NULL
);

-- Leituras
CREATE TABLE power_leituras (
    id BIGSERIAL PRIMARY KEY,
    equipamento_id BIGINT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    consumo_watts DECIMAL NOT NULL,

    CONSTRAINT fk_leitura_equipamento FOREIGN KEY (equipamento_id)
        REFERENCES power_equipamentos(id)
        ON DELETE CASCADE
);

-- Alertas
CREATE TABLE power_alertas (
   id BIGSERIAL PRIMARY KEY,
   equipamento_id BIGINT NOT NULL,
   mensagem VARCHAR(255) NOT NULL,
   nivel VARCHAR(20),
   data_alerta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

   CONSTRAINT fk_alerta_equipamento FOREIGN KEY (equipamento_id)
       REFERENCES power_equipamentos(id)
       ON DELETE CASCADE
);

-- Ações Automáticas
CREATE TABLE power_acoes_automaticas (
     id BIGSERIAL PRIMARY KEY,
     equipamento_id BIGINT NOT NULL,
     tipo_acao VARCHAR(50) NOT NULL,
     data_acao TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

     CONSTRAINT fk_acao_equipamento FOREIGN KEY (equipamento_id)
         REFERENCES power_equipamentos(id)
         ON DELETE CASCADE
);
