package org.example.tarolando.Estabelecimento.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "estabelecimento")
@Data
@NoArgsConstructor
public class EstabelecimentoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    private String endereco;
    private String telefone;
    private String categoria;

    @Column(name = "foto_url")
    private String fotoUrl;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm = LocalDateTime.now();

    @OneToMany(mappedBy = "estabelecimento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity> postagens = new ArrayList<>();
}