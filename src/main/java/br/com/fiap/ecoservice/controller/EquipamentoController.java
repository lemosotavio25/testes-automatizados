package br.com.fiap.ecoservice.controller;

import br.com.fiap.ecoservice.dto.EquipamentoRequestDTO;
import br.com.fiap.ecoservice.dto.EquipamentoResponseDTO;
import br.com.fiap.ecoservice.model.Equipamento;
import br.com.fiap.ecoservice.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/equipamentos")
public class EquipamentoController {

    @Autowired
    private EquipamentoService equipamentoService;

    @GetMapping
    public ResponseEntity<List<EquipamentoResponseDTO>> listarTodos() {
        List<Equipamento> equipamentos = equipamentoService.listarTodos();
        List<EquipamentoResponseDTO> response = equipamentos.stream()
                .map(EquipamentoResponseDTO::new)
                .toList();
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipamentoResponseDTO> buscarPorId(@PathVariable Long id) {
        Optional<Equipamento> equipamento = equipamentoService.buscarPorId(id);
        
        return equipamento
                .map(e -> ResponseEntity.ok(new EquipamentoResponseDTO(e)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EquipamentoResponseDTO> cadastrar(@RequestBody @Valid EquipamentoRequestDTO dto) {
        Equipamento equipamento = new Equipamento();
        equipamento.setNome(dto.nome());
        equipamento.setLocalizacao(dto.localizacao());
        equipamento.setStatus(dto.status() != null ? dto.status() : "LIGADO");
        equipamento.setConsumoWatts(dto.consumoWatts());
        equipamento.setLimiteEnergia(dto.limiteEnergia());
        equipamento.setUltimoUso(LocalDateTime.now());
        
        Equipamento salvo = equipamentoService.salvar(equipamento);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new EquipamentoResponseDTO(salvo));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EquipamentoResponseDTO> atualizar(@PathVariable Long id, @RequestBody @Valid EquipamentoRequestDTO dto) {
        Optional<Equipamento> equipamentoOpt = equipamentoService.buscarPorId(id);
        
        if (equipamentoOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Equipamento equipamento = equipamentoOpt.get();
        equipamento.setNome(dto.nome());
        equipamento.setLocalizacao(dto.localizacao());
        if (dto.status() != null) {
            equipamento.setStatus(dto.status());
        }
        equipamento.setConsumoWatts(dto.consumoWatts());
        equipamento.setLimiteEnergia(dto.limiteEnergia());
        
        Equipamento atualizado = equipamentoService.salvar(equipamento);
        
        return ResponseEntity.ok(new EquipamentoResponseDTO(atualizado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        Optional<Equipamento> equipamento = equipamentoService.buscarPorId(id);
        
        if (equipamento.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        equipamentoService.remover(id);
        
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/desligar")
    public ResponseEntity<?> desligarEquipamento(@PathVariable Long id) {
        boolean sucesso = equipamentoService.desligarEquipamento(id);
        
        if (!sucesso) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}/alerta")
    public ResponseEntity<?> verificarAlerta(@PathVariable Long id) {
        String alerta = equipamentoService.criarAlerta(id);
        
        if (alerta == null) {
            return ResponseEntity.ok(Map.of("status", "normal", "mensagem", "Consumo dentro do limite"));
        }
        
        return ResponseEntity.ok(Map.of("status", "alerta", "mensagem", alerta));
    }

    @GetMapping("/monitoramento")
    public ResponseEntity<?> monitorarEquipamentos() {
        List<Long> desligados = equipamentoService.monitorarEDesligarAutomaticamente();
        
        if (desligados.isEmpty()) {
            return ResponseEntity.ok(Map.of("status", "ok", "mensagem", "Nenhum equipamento precisou ser desligado"));
        }
        
        return ResponseEntity.ok(Map.of(
            "status", "alerta", 
            "mensagem", "Equipamentos desligados automaticamente devido ao consumo excessivo",
            "equipamentosDesligados", desligados
        ));
    }
}