package org.example.tarolando.Estabelecimento.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
// Esconde os campos internos do proxy lazy do Hibernate, que vazavam no JSON
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EstabelecimentoEntity {

    // No POST o id é ignorado (o banco gera). No PUT ele é obrigatório.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(description = "Gerado pelo banco. Ignorado no POST, obrigatório no PUT.",
            example = "9c4c8f52-1f1d-4a3a-9f10-6a2f6b6f4d21")
    private UUID id;

    @NotBlank(message = "nome é obrigatório")
    @Size(max = 120, message = "nome deve ter no máximo 120 caracteres")
    @Column(nullable = false, length = 120)
    @Schema(example = "Bar do Zé")
    private String nome;

    @NotBlank(message = "email é obrigatório")
    @Email(message = "email inválido")
    @Size(max = 150, message = "email deve ter no máximo 150 caracteres")
    @Column(nullable = false, unique = true, length = 150)
    @Schema(example = "contato@bardoze.com.br")
    private String email;

    // Aceita no corpo da requisição, mas nunca sai nas respostas
    @NotBlank(message = "senhaHash é obrigatório")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Column(name = "senha_hash", nullable = false)
    @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, example = "senhaSuperSecreta123")
    private String senhaHash;

    @Schema(example = "Rua das Flores, 123 - Centro, Franca/SP")
    private String endereco;

    @Schema(example = "(16) 99999-1234")
    private String telefone;

    @Schema(example = "bar")
    private String categoria;

    // Preenchida só pelo upload em /me/foto; cadastro e PUT ignoram o que vier no corpo
    @Column(name = "foto_url")
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY,
            description = "Somente leitura: definida pelo upload em /api/estabelecimentos/me/foto.",
            example = "https://fpdqrinichsydlrqoejd.supabase.co/storage/v1/object/public/fotos/estabelecimentos/9c4c8f52-1f1d-4a3a-9f10-6a2f6b6f4d21.jpg")
    private String fotoUrl;

    @Column(name = "criado_em")
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "2026-09-06T21:24:28")
    private LocalDateTime criadoEm = LocalDateTime.now();

    // Lado inverso do relacionamento: serializar aqui cria o ciclo
    // estabelecimento -> postagens -> estabelecimento -> ...
    // As postagens de um estabelecimento saem por /api/postagens.
    @JsonIgnore
    @OneToMany(mappedBy = "estabelecimento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<org.example.tarolando.GestaoPostagens.Entity.GestaoPostagensEntity> postagens = new ArrayList<>();
}
