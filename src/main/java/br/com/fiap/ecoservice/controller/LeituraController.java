package br.com.fiap.ecoservice.controller;

import br.com.fiap.ecoservice.dto.LeituraRequestDTO;
import br.com.fiap.ecoservice.dto.LeituraResponseDTO;
import br.com.fiap.ecoservice.model.Leitura;
import br.com.fiap.ecoservice.service.LeituraService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/leituras")
public class LeituraController {

    @Autowired
    private LeituraService leituraService;

    @GetMapping
    public ResponseEntity<List<LeituraResponseDTO>> listarTodas() {
        List<Leitura> leituras = leituraService.listarTodas();
        List<LeituraResponseDTO> response = leituras.stream()
                .map(LeituraResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/equipamento/{id}")
    public ResponseEntity<List<LeituraResponseDTO>> buscarPorEquipamento(@PathVariable Long id) {
        List<Leitura> leituras = leituraService.buscarPorEquipamento(id);
        List<LeituraResponseDTO> response = leituras.stream()
                .map(LeituraResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/periodo")
    public ResponseEntity<List<LeituraResponseDTO>> buscarPorPeriodo(
            @RequestParam Long equipamentoId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        
        List<Leitura> leituras = leituraService.buscarPorPeriodo(equipamentoId, inicio, fim);
        List<LeituraResponseDTO> response = leituras.stream()
                .map(LeituraResponseDTO::new)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<LeituraResponseDTO> registrar(@RequestBody @Valid LeituraRequestDTO dto) {
        Leitura leitura = leituraService.registrarLeitura(
                dto.equipamentoId(),
                dto.consumoWatts(),
                dto.timestamp()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LeituraResponseDTO(leitura));
    }

    @GetMapping("/estatisticas/{equipamentoId}")
    public ResponseEntity<Map<String, Object>> obterEstatisticas(@PathVariable Long equipamentoId) {
        Double consumoMedio = leituraService.calcularConsumoMedio(equipamentoId);
        Integer consumoMaximo = leituraService.encontrarConsumoMaximo(equipamentoId);
        
        Map<String, Object> estatisticas = Map.of(
                "equipamentoId", equipamentoId,
                "consumoMedio", consumoMedio != null ? consumoMedio : 0,
                "consumoMaximo", consumoMaximo != null ? consumoMaximo : 0
        );
        
        return ResponseEntity.ok(estatisticas);
    }
}