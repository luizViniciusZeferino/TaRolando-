package org.example.tarolando.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Corpo do PUT /api/estabelecimentos/me: só os dados do local.
 * Email, senha e foto ficam de fora; a senha tem endpoint próprio e a foto também.
 */
public record AtualizarEstabelecimentoRequest(

        @NotBlank(message = "nome é obrigatório")
        @Size(max = 120, message = "nome deve ter no máximo 120 caracteres")
        @Schema(example = "Bar do Zé")
        String nome,

        @Size(max = 255, message = "categoria deve ter no máximo 255 caracteres")
        @Schema(example = "bar")
        String categoria,

        @Size(max = 255, message = "endereco deve ter no máximo 255 caracteres")
        @Schema(example = "Rua das Flores, 123 - Centro, Franca/SP")
        String endereco,

        @Size(max = 255, message = "telefone deve ter no máximo 255 caracteres")
        @Schema(example = "(16) 99999-1234")
        String telefone
) {}
