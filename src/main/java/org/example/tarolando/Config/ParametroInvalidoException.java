package org.example.tarolando.Config;

/** Parâmetro de requisição com valor incoerente (ex.: data inicial depois da final); vira 400. */
public class ParametroInvalidoException extends RuntimeException {
    public ParametroInvalidoException(String mensagem) {
        super(mensagem);
    }
}
