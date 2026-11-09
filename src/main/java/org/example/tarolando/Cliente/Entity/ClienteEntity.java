package org.example.tarolando.Cliente.Entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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

        @NotBlank(message = "nome é obrigatório")
        @Size(max = 120, message = "nome deve ter no máximo 120 caracteres")
        @Column(nullable = false, length = 120)
        private String nome;

        @NotBlank(message = "email é obrigatório")
        @Email(message = "email inválido")
        @Size(max = 150, message = "email deve ter no máximo 150 caracteres")
        @Column(nullable = false, unique = true, length = 150)
        private String email;

        // Aceita no corpo da requisição, mas nunca sai nas respostas
        @NotBlank(message = "senhaHash é obrigatório")
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        @Column(name = "senha_hash", nullable = false)
        private String senhaHash;

        @Column(name = "criado_em")
        private LocalDateTime criadoEm = LocalDateTime.now();
    }

