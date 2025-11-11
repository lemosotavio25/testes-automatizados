package br.com.fiap.ecoservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "power_alertas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "equipamento_id", nullable = false)
    private Equipamento equipamento;
    
    @Column(nullable = false)
    private String mensagem;
    
    private String nivel;
    
    @Column(name = "data_alerta")
    private LocalDateTime dataAlerta = LocalDateTime.now();
}