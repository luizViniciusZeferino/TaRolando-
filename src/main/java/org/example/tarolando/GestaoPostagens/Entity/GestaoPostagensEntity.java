package org.example.tarolando.GestaoPostagens.Entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "gestao_postagens")
@Data
@NoArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class GestaoPostagensEntity {

    // No POST o id é ignorado (o banco gera). No PUT ele é obrigatório.
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Schema(description = "Gerado pelo banco. Ignorado no POST, obrigatório no PUT.",
            example = "5b7a0c3e-2d4f-4c11-8a90-1e2f3a4b5c6d")
    private UUID id;

    // Só o id é enviado no corpo, então não se valida em cascata o objeto aninhado
    @NotNull(message = "estabelecimento é obrigatório (objeto com o campo id)")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "estabelecimento_id", nullable = false)
    @Schema(description = "Envie apenas o id de um estabelecimento já cadastrado: {\"id\": \"...\"}")
    private org.example.tarolando.Estabelecimento.Entity.EstabelecimentoEntity estabelecimento;

    @NotBlank(message = "titulo é obrigatório")
    @Size(max = 120, message = "titulo deve ter no máximo 120 caracteres")
    @Column(nullable = false, length = 120)
    @Schema(example = "Noite de Karaokê")
    private String titulo;

    // text em vez do varchar(255) padrão, para caber um texto de verdade
    @Size(max = 2000, message = "descricao deve ter no máximo 2000 caracteres")
    @Column(columnDefinition = "text")
    @Schema(example = "Entrada gratuita até as 20h")
    private String descricao;

    // Preenchida só pelo endpoint de upload; o PUT da postagem não mexe nela
    @Column(name = "foto_url")
    @Schema(description = "Somente leitura: definida pelo upload em /{id}/foto.",
            example = "https://fpdqrinichsydlrqoejd.supabase.co/storage/v1/object/public/fotos/postagens/5b7a0c3e-2d4f-4c11-8a90-1e2f3a4b5c6d.jpg")
    private String fotoUrl;

    @NotBlank(message = "tipo é obrigatório")
    @Size(max = 60, message = "tipo deve ter no máximo 60 caracteres")
    @Column(nullable = false, length = 60)
    @Schema(example = "evento")
    private String tipo;

    @NotNull(message = "data é obrigatória (formato yyyy-MM-dd)")
    @Column(nullable = false)
    @Schema(type = "string", format = "date", example = "2026-09-20")
    private LocalDate data;

    @NotNull(message = "horaInicio é obrigatória (formato HH:mm ou HH:mm:ss)")
    @Column(name = "hora_inicio", nullable = false)
    @Schema(type = "string", example = "20:00:00")
    private LocalTime horaInicio;

    @NotNull(message = "horaFim é obrigatória (formato HH:mm ou HH:mm:ss)")
    @Column(name = "hora_fim", nullable = false)
    @Schema(type = "string", example = "23:30:00")
    private LocalTime horaFim;

    // null = preço não informado; 0 = gratuito
    @DecimalMin(value = "0.00", message = "preco não pode ser negativo")
    @Digits(integer = 8, fraction = 2, message = "preco deve ter no máximo 2 casas decimais")
    @Column(precision = 10, scale = 2)
    @Schema(description = "Opcional. 0 = gratuito; ausente = não informado.", example = "25.00")
    private BigDecimal preco;

    // Postagem desativada some das listagens públicas, mas continua visível para o dono.
    // O default no banco preenche as linhas que já existiam quando a coluna foi criada.
    @Column(nullable = false)
    @ColumnDefault("true")
    @Schema(description = "Alterado apenas pelos endpoints de ativar/desativar.", example = "true")
    private boolean ativa = true;
}
