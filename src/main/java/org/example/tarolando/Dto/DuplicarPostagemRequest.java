package org.example.tarolando.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Corpo do POST /{id}/duplicar: a cópia leva tudo da original, menos a data. */
public record DuplicarPostagemRequest(

        @NotNull(message = "data é obrigatória (formato yyyy-MM-dd)")
        @Schema(type = "string", format = "date", example = "2026-09-27")
        LocalDate data
) {}
