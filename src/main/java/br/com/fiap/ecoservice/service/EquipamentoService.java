package br.com.fiap.ecoservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import br.com.fiap.ecoservice.model.Equipamento;
import br.com.fiap.ecoservice.repository.EquipamentoRepository;

@Service
public class EquipamentoService {
    
    @Autowired
    private EquipamentoRepository equipamentoRepository;
    
    /**
     * Obtém todos os equipamentos cadastrados
     */
    public List<Equipamento> listarTodos() {
        return equipamentoRepository.findAll();
    }
    
    /**
     * Busca um equipamento pelo ID
     */
    public Optional<Equipamento> buscarPorId(Long id) {
        return equipamentoRepository.findById(id);
    }
    
    /**
     * Salva ou atualiza um equipamento
     */
    public Equipamento salvar(Equipamento equipamento) {
        return equipamentoRepository.save(equipamento);
    }
    
    /**
     * Remove um equipamento
     */
    public void remover(Long id) {
        equipamentoRepository.deleteById(id);
    }
    
    /**
     * Verifica se o consumo do equipamento está acima do limite
     * @return true se o consumo estiver acima do limite
     */
    public boolean verificarConsumo(Long equipamentoId) {
        Optional<Equipamento> equipamento = equipamentoRepository.findById(equipamentoId);
        
        if (equipamento.isPresent()) {
            return equipamento.get().getConsumoWatts() > equipamento.get().getLimiteEnergia();
        }
        
        return false;
    }
    
    /**
     * Cria um alerta para equipamento com consumo acima do limite
     * @return mensagem de alerta ou null se não houver problema
     */
    public String criarAlerta(Long equipamentoId) {
        Optional<Equipamento> equipamento = equipamentoRepository.findById(equipamentoId);
        
        if (equipamento.isPresent() && verificarConsumo(equipamentoId)) {
            int excesso = equipamento.get().getConsumoWatts() - equipamento.get().getLimiteEnergia();
            return "ALERTA: O equipamento " + equipamento.get().getNome() + 
                   " está consumindo " + excesso + 
                   " watts acima do limite estabelecido.";
        }
        
        return null;
    }
    
    /**
     * Desliga o equipamento (muda status para "DESLIGADO")
     * @return true se a operação for bem sucedida
     */
    public boolean desligarEquipamento(Long equipamentoId) {
        Optional<Equipamento> equipamentoOpt = equipamentoRepository.findById(equipamentoId);
        
        if (equipamentoOpt.isPresent()) {
            Equipamento equipamento = equipamentoOpt.get();
            equipamento.setStatus("DESLIGADO");
            equipamento.setUltimoUso(LocalDateTime.now());
            equipamentoRepository.save(equipamento);
            return true;
        }
        
        return false;
    }
    
    /**
     * Monitora equipamentos e desliga automaticamente aqueles com consumo acima do limite
     * @return lista de IDs dos equipamentos desligados
     */
    public List<Long> monitorarEDesligarAutomaticamente() {
        List<Equipamento> equipamentos = equipamentoRepository.findAll();
        
        return equipamentos.stream()
            .filter(e -> "LIGADO".equals(e.getStatus()) && e.getConsumoWatts() > e.getLimiteEnergia())
            .map(e -> {
                e.setStatus("DESLIGADO");
                e.setUltimoUso(LocalDateTime.now());
                equipamentoRepository.save(e);
                return e.getId();
            })
            .toList();
    }
}