package br.com.fiap.ecoservice.controller;

import br.com.fiap.ecoservice.dto.AcaoAutomaticaResponseDTO;
import br.com.fiap.ecoservice.model.AcaoAutomatica;
import br.com.fiap.ecoservice.service.AcaoAutomaticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/acoes-automaticas")
public class AcaoAutomaticaController {

    @Autowired
    private AcaoAutomaticaService acaoAutomaticaService;

    @GetMapping
    public ResponseEntity<List<AcaoAutomaticaResponseDTO>> listarTodas() {
        List<AcaoAutomatica> acoes = acaoAutomaticaService.listarTodas();
        List<AcaoAutomaticaResponseDTO> response = acoes.stream()
                .map(AcaoAutomaticaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/equipamento/{id}")
    public ResponseEntity<List<AcaoAutomaticaResponseDTO>> buscarPorEquipamento(@PathVariable Long id) {
        List<AcaoAutomatica> acoes = acaoAutomaticaService.buscarPorEquipamento(id);
        List<AcaoAutomaticaResponseDTO> response = acoes.stream()
                .map(AcaoAutomaticaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/tipo/{tipo}")
    public ResponseEntity<List<AcaoAutomaticaResponseDTO>> buscarPorTipo(@PathVariable String tipo) {
        List<AcaoAutomatica> acoes = acaoAutomaticaService.buscarPorTipo(tipo);
        List<AcaoAutomaticaResponseDTO> response = acoes.stream()
                .map(AcaoAutomaticaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/periodo")
    public ResponseEntity<List<AcaoAutomaticaResponseDTO>> buscarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        
        List<AcaoAutomatica> acoes = acaoAutomaticaService.buscarPorPeriodo(inicio, fim);
        List<AcaoAutomaticaResponseDTO> response = acoes.stream()
                .map(AcaoAutomaticaResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
}