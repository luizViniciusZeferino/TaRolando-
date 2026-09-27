package org.example.tarolando.Config;

// Lançada quando o usuário está autenticado mas não é o dono do recurso,
// ou não tem o papel necessário para a operação.
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
