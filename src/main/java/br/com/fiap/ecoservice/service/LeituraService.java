package br.com.fiap.ecoservice.service;

import br.com.fiap.ecoservice.model.Alerta;
import br.com.fiap.ecoservice.model.Equipamento;
import br.com.fiap.ecoservice.model.Leitura;
import br.com.fiap.ecoservice.repository.AlertaRepository;
import br.com.fiap.ecoservice.repository.EquipamentoRepository;
import br.com.fiap.ecoservice.repository.LeituraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class LeituraService {

    @Autowired
    private LeituraRepository leituraRepository;

    @Autowired
    private EquipamentoRepository equipamentoRepository;
    
    @Autowired
    private AlertaRepository alertaRepository;

    @Autowired
    private EquipamentoService equipamentoService;
    
    @Autowired
    private AcaoAutomaticaService acaoAutomaticaService;

    /**
     * Obtém todas as leituras cadastradas
     */
    public List<Leitura> listarTodas() {
        return leituraRepository.findAll();
    }

    /**
     * Busca leituras por ID do equipamento
     */
    public List<Leitura> buscarPorEquipamento(Long equipamentoId) {
        return leituraRepository.findByEquipamentoId(equipamentoId);
    }

    /**
     * Busca leituras por período
     */
    public List<Leitura> buscarPorPeriodo(Long equipamentoId, LocalDateTime inicio, LocalDateTime fim) {
        return leituraRepository.findByEquipamentoIdAndTimestampBetween(equipamentoId, inicio, fim);
    }

    /**
     * Registra uma nova leitura de sensor
     * @return A leitura salva
     */
    public Leitura registrarLeitura(Long equipamentoId, Integer consumoWatts, LocalDateTime timestamp) {
        Optional<Equipamento> equipamentoOpt = equipamentoRepository.findById(equipamentoId);
        
        if (equipamentoOpt.isEmpty()) {
            throw new RuntimeException("Equipamento não encontrado");
        }
        
        Equipamento equipamento = equipamentoOpt.get();
        
        // Atualiza o consumo atual do equipamento
        equipamento.setConsumoWatts(consumoWatts);
        equipamento.setUltimoUso(timestamp != null ? timestamp : LocalDateTime.now());
        equipamentoRepository.save(equipamento);
        
        // Cria e salva a leitura
        Leitura leitura = new Leitura();
        leitura.setEquipamento(equipamento);
        leitura.setConsumoWatts(consumoWatts);
        leitura.setTimestamp(timestamp != null ? timestamp : LocalDateTime.now());
        
        // Verifica se o consumo excede o limite e cria um alerta
        if (consumoWatts > equipamento.getLimiteEnergia()) {
            int excesso = consumoWatts - equipamento.getLimiteEnergia();
            String mensagem = String.format(
                "Consumo excessivo: %d watts acima do limite de %d watts", 
                excesso, 
                equipamento.getLimiteEnergia()
            );
            
            // Cria alerta de consumo excessivo
            alertaRepository.save(new Alerta(
                null, 
                equipamento, 
                mensagem,
                "CRITICAL", 
                LocalDateTime.now()
            ));
            
            // Se o equipamento estiver ligado, registra e executa ação de desligamento
            if ("LIGADO".equals(equipamento.getStatus())) {
                // Registra a ação automática de desligamento
                acaoAutomaticaService.registrar(equipamento, "DESLIGAMENTO");
                equipamentoService.desligarEquipamento(equipamentoId);
            } else {
                // Registra apenas a notificação de excesso se já estiver desligado
                acaoAutomaticaService.registrar(equipamento, "NOTIFICACAO_EMAIL");
            }
        } 
        // Se o consumo for muito baixo (abaixo de 20% do limite), podemos registrar ação de ociosidade
        else if (consumoWatts < (equipamento.getLimiteEnergia() * 0.2)) {
            if ("LIGADO".equals(equipamento.getStatus())) {
                // Registra ação de redução de potência para equipamentos ociosos
                acaoAutomaticaService.registrar(equipamento, "REDUZIR_POTENCIA");
            }
        }
        
        return leituraRepository.save(leitura);
    }

    /**
     * Calcula o consumo médio para um equipamento
     */
    public Double calcularConsumoMedio(Long equipamentoId) {
        return leituraRepository.calcularConsumoMedio(equipamentoId);
    }

    /**
     * Encontra o consumo máximo registrado para um equipamento
     */
    public Integer encontrarConsumoMaximo(Long equipamentoId) {
        return leituraRepository.encontrarConsumoMaximo(equipamentoId);
    }
}