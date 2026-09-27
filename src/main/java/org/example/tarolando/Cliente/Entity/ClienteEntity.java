package org.example.tarolando.Cliente.Entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

    @Entity
    @Table(name = "cliente")
    @Data
    @NoArgsConstructor
    public class ClienteEntity {

        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID id;

        @Column(nullable = false, length = 120)
        private String nome;

        @Column(nullable = false, unique = true, length = 150)
        private String email;

        // Aceita no corpo da requisição, mas nunca sai nas respostas
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Column(name = "senha_hash", nullable = false)
        private String senhaHash;

        @Column(name = "criado_em")
        private LocalDateTime criadoEm = LocalDateTime.now();
    }

