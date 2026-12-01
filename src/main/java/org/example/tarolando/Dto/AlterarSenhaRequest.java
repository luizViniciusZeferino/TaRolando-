package org.example.tarolando.Dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Corpo do PUT /api/clientes/me/senha e /api/estabelecimentos/me/senha: a senha atual confirma que é o dono da conta mexendo. */
public record AlterarSenhaRequest(

        @NotBlank(message = "senhaAtual é obrigatória")
        @Schema(example = "senhaAntiga123")
        String senhaAtual,

        @NotBlank(message = "novaSenha é obrigatória")
        @Size(min = 6, max = 72, message = "novaSenha deve ter entre 6 e 72 caracteres")
        @Schema(example = "senhaNova456")
        String novaSenha
) {}
