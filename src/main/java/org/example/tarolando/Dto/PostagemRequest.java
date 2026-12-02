package org.example.tarolando.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

/**
 * Corpo de entrada de POST e PUT de postagem. Não tem o campo estabelecimento
 * de propósito: o dono vem do token, para ninguém publicar no nome de outro.
 */
public record PostagemRequest(

        @Schema(description = "Ignorado no POST; obrigatório no PUT.")
        UUID id,

        @NotBlank(message = "titulo é obrigatório")
        @Size(max = 120, message = "titulo deve ter no máximo 120 caracteres")
        @Schema(example = "Noite de Karaokê")
        String titulo,

        @NotBlank(message = "descricao é obrigatória")
        @Size(max = 2000, message = "descricao deve ter no máximo 2000 caracteres")
        @Schema(example = "Entrada gratuita até as 20h")
        String descricao,

        @NotBlank(message = "tipo é obrigatório")
        @Size(max = 60, message = "tipo deve ter no máximo 60 caracteres")
        @Schema(example = "evento")
        String tipo,

        @NotNull(message = "data é obrigatória (formato yyyy-MM-dd)")
        @Schema(type = "string", format = "date", example = "2026-09-20")
        LocalDate data,

        @NotNull(message = "horaInicio é obrigatória (formato HH:mm ou HH:mm:ss)")
        @Schema(type = "string", example = "20:00")
        LocalTime horaInicio,

        @NotNull(message = "horaFim é obrigatória (formato HH:mm ou HH:mm:ss)")
        @Schema(type = "string", example = "23:30")
        LocalTime horaFim,

        @NotNull(message = "preco é obrigatório (use 0 para gratuito)")
        @DecimalMin(value = "0.00", message = "preco não pode ser negativo")
        @Digits(integer = 8, fraction = 2, message = "preco deve ter no máximo 2 casas decimais")
        @Schema(description = "Obrigatório. 0 = gratuito.", example = "25.00")
        BigDecimal preco
) {}
