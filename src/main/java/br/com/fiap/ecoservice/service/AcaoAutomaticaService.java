package br.com.fiap.ecoservice.service;

import br.com.fiap.ecoservice.model.AcaoAutomatica;
import br.com.fiap.ecoservice.model.Equipamento;
import br.com.fiap.ecoservice.repository.AcaoAutomaticaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AcaoAutomaticaService {

    @Autowired
    private AcaoAutomaticaRepository repository;

    /**
     * Registra uma nova ação automática realizada pelo sistema
     * @param equipamento Equipamento envolvido na ação
     * @param tipo Tipo de ação (DESLIGAMENTO, NOTIFICACAO_EMAIL, REDUZIR_POTENCIA)
     * @return A ação automática registrada
     */
    public AcaoAutomatica registrar(Equipamento equipamento, String tipo) {
        AcaoAutomatica acao = new AcaoAutomatica();
        acao.setEquipamento(equipamento);
        acao.setTipoAcao(tipo);
        acao.setDataAcao(LocalDateTime.now());
        return repository.save(acao);
    }
    
    /**
     * Obtém todas as ações automáticas registradas
     */
    public List<AcaoAutomatica> listarTodas() {
        return repository.findAll();
    }
    
    /**
     * Busca ações automáticas por equipamento
     */
    public List<AcaoAutomatica> buscarPorEquipamento(Long equipamentoId) {
        return repository.findByEquipamentoId(equipamentoId);
    }
    
    /**
     * Busca ações automáticas por período
     */
    public List<AcaoAutomatica> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        return repository.findByDataAcaoBetween(inicio, fim);
    }
    
    /**
     * Busca ações automáticas por tipo
     */
    public List<AcaoAutomatica> buscarPorTipo(String tipoAcao) {
        return repository.findByTipoAcao(tipoAcao);
    }
    
    /**
     * Busca ações automáticas por equipamento e tipo
     */
    public List<AcaoAutomatica> buscarPorEquipamentoETipo(Long equipamentoId, String tipoAcao) {
        return repository.findByEquipamentoIdAndTipoAcao(equipamentoId, tipoAcao);
    }
}