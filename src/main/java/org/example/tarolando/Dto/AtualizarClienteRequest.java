package org.example.tarolando.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do PUT /api/clientes/me: por enquanto o cliente só troca o nome. */
public record AtualizarClienteRequest(

        @NotBlank(message = "nome é obrigatório")
        @Size(max = 120, message = "nome deve ter no máximo 120 caracteres")
        @Schema(example = "Maria Souza")
        String nome
) {}
