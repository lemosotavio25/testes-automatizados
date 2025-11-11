package br.com.fiap.ecoservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "power_equipamentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class Equipamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;
    
    @Column(length = 150)
    private String localizacao;
    
    @Column(length = 20)
    private String status = "LIGADO";
    
    @Column(name = "consumo_watts")
    private Integer consumoWatts;
    
    @Column(name = "ultimo_uso")
    private LocalDateTime ultimoUso;
    
    @Column(nullable = false, name = "limite_energia")
    private Integer limiteEnergia;
}