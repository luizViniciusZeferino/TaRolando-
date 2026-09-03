package org.example.tarolando.GestaoPostagens.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "gestao_postagens")
@Data
@NoArgsConstructor
public class GestaoPostagensEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    private org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity estabelecimento;

    @Column(nullable = false, length = 120)
    private String titulo;

    private String descricao;

    @Column(nullable = false, length = 60)
    private String tipo;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fim", nullable = false)
    private LocalTime horaFim;
}