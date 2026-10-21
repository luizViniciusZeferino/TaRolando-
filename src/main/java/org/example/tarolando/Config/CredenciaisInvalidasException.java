package org.example.tarolando.Config;

// Lançada quando o email não existe ou a senha não confere. Sem distinguir os
// dois casos: informar qual dos dois falhou revelaria quais emails estão cadastrados.
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException() {
        super("Email ou senha inválidos.");
    }
}
