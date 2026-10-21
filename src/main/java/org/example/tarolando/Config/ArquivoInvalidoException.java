package org.example.tarolando.Config;

/** Upload recusado (vazio, tipo não aceito ou conteúdo que não é imagem); vira 400. */
public class ArquivoInvalidoException extends RuntimeException {
    public ArquivoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
