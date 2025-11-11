package br.com.fiap.ecoservice.controller;

import br.com.fiap.ecoservice.dto.AlertaResponseDTO;
import br.com.fiap.ecoservice.model.Alerta;
import br.com.fiap.ecoservice.repository.AlertaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/alertas")
public class AlertaController {

    @Autowired
    private AlertaRepository alertaRepository;

    @GetMapping
    public ResponseEntity<List<AlertaResponseDTO>> listarTodos() {
        List<Alerta> alertas = alertaRepository.findAll();
        List<AlertaResponseDTO> response = alertas.stream()
                .map(AlertaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/equipamento/{id}")
    public ResponseEntity<List<AlertaResponseDTO>> buscarPorEquipamento(@PathVariable Long id) {
        List<Alerta> alertas = alertaRepository.findByEquipamentoId(id);
        List<AlertaResponseDTO> response = alertas.stream()
                .map(AlertaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/periodo")
    public ResponseEntity<List<AlertaResponseDTO>> buscarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        
        List<Alerta> alertas = alertaRepository.findByDataAlertaBetween(inicio, fim);
        List<AlertaResponseDTO> response = alertas.stream()
                .map(AlertaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/nivel/{nivel}")
    public ResponseEntity<List<AlertaResponseDTO>> buscarPorNivel(@PathVariable String nivel) {
        List<Alerta> alertas = alertaRepository.findByNivel(nivel.toUpperCase());
        List<AlertaResponseDTO> response = alertas.stream()
                .map(AlertaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
}