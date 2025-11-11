-- Equipamentos iniciais
INSERT INTO power_equipamentos (nome, localizacao, status, consumo_watts, limite_energia)
VALUES ('Servidor Principal', 'Data Center 1', 'ATIVO', 500, 1000);

INSERT INTO power_equipamentos (nome, localizacao, status, consumo_watts, limite_energia)
VALUES ('Ar Condicionado', 'Sala de Reuniões', 'ATIVO', 200, 300);

INSERT INTO power_equipamentos (nome, localizacao, status, consumo_watts, limite_energia)
VALUES ('Luz Corredor', 'Bloco A', 'OCIOSO', 50, 150);

-- Leituras simuladas
INSERT INTO power_leituras (equipamento_id, timestamp, consumo_watts)
VALUES (1, NOW() - INTERVAL '30 minutes', 600);

INSERT INTO power_leituras (equipamento_id, timestamp, consumo_watts)
VALUES (2, NOW() - INTERVAL '20 minutes', 250);

INSERT INTO power_leituras (equipamento_id, timestamp, consumo_watts)
VALUES (3, NOW() - INTERVAL '15 minutes', 40);

-- Alertas gerados
INSERT INTO power_alertas (equipamento_id, mensagem, nivel)
VALUES (1, 'Consumo acima do limite', 'CRITICAL');

INSERT INTO power_alertas (equipamento_id, mensagem, nivel)
VALUES (3, 'Equipamento ocioso por muito tempo', 'WARNING');

-- Ações automáticas simuladas
INSERT INTO power_acoes_automaticas (equipamento_id, tipo_acao)
VALUES (3, 'DESLIGAMENTO');

INSERT INTO power_acoes_automaticas (equipamento_id, tipo_acao)
VALUES (1, 'ENVIO_ALERTA');
