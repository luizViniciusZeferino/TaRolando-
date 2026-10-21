package org.example.tarolando.Config;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;


@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> campos = new TreeMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(erro -> campos.put(erro.getField(), erro.getDefaultMessage()));
        Map<String, Object> corpo = corpoBase(HttpStatus.BAD_REQUEST, "Campos inválidos");
        corpo.put("campos", campos);
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> tratarJsonIlegivel(HttpMessageNotReadableException ex) {
        Map<String, Object> corpo = corpoBase(HttpStatus.BAD_REQUEST,
                "JSON inválido ou com tipo incompatível. Verifique o formato dos campos "
                        + "(data: yyyy-MM-dd, hora: HH:mm:ss, estabelecimento: objeto com id em UUID).");
        corpo.put("detalhe", causaRaiz(ex).getMessage());
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> tratarTipoDeParametro(MethodArgumentTypeMismatchException ex) {
        String esperado = ex.getRequiredType() == null ? "outro tipo" : ex.getRequiredType().getSimpleName();
        return ResponseEntity.badRequest().body(corpoBase(HttpStatus.BAD_REQUEST,
                "Parâmetro '" + ex.getName() + "' inválido: esperado " + esperado + "."));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarIntegridade(DataIntegrityViolationException ex) {
        String causa = causaRaiz(ex).getMessage();
        String mensagem;
        HttpStatus status;
        if (causa != null && causa.contains("duplicate key")) {
            status = HttpStatus.CONFLICT;
            mensagem = "Já existe um registro com esse valor único (o email precisa ser exclusivo).";
        } else if (causa != null && causa.contains("foreign key")) {
            status = HttpStatus.BAD_REQUEST;
            mensagem = "Referência inexistente: o estabelecimento informado não foi encontrado.";
        } else {
            status = HttpStatus.CONFLICT;
            mensagem = "A operação viola uma restrição do banco de dados.";
        }
        Map<String, Object> corpo = corpoBase(status, mensagem);
        corpo.put("detalhe", causa);
        return ResponseEntity.status(status).body(corpo);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, Object>> tratarCredenciais(CredenciaisInvalidasException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(corpoBase(HttpStatus.UNAUTHORIZED, ex.getMessage()));
    }

    @ExceptionHandler(AcessoNegadoException.class)
    public ResponseEntity<Map<String, Object>> tratarAcessoNegado(AcessoNegadoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(corpoBase(HttpStatus.FORBIDDEN, ex.getMessage()));
    }

    @ExceptionHandler({ArquivoInvalidoException.class, ParametroInvalidoException.class})
    public ResponseEntity<Map<String, Object>> tratarRequisicaoInvalida(RuntimeException ex) {
        return ResponseEntity.badRequest().body(corpoBase(HttpStatus.BAD_REQUEST, ex.getMessage()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, Object>> tratarArquivoGrande(MaxUploadSizeExceededException ex) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE)
                .body(corpoBase(HttpStatus.CONTENT_TOO_LARGE, "A foto deve ter no máximo 5 MB."));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, Object>> tratarNaoEncontrado(EntityNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(corpoBase(HttpStatus.NOT_FOUND, ex.getMessage()));
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<Map<String, Object>> tratarLockOtimista(ObjectOptimisticLockingFailureException ex) {
        Map<String, Object> corpo = corpoBase(HttpStatus.CONFLICT,
                "O registro informado nao existe mais ou foi alterado por outra transacao. "
                        + "Em POST nao envie o campo id; em PUT use um id existente.");
        corpo.put("detalhe", causaRaiz(ex).getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(corpo);
    }

    private Map<String, Object> corpoBase(HttpStatus status, String mensagem) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("timestamp", LocalDateTime.now().toString());
        corpo.put("status", status.value());
        corpo.put("error", status.getReasonPhrase());
        corpo.put("mensagem", mensagem);
        return corpo;
    }

    private Throwable causaRaiz(Throwable ex) {
        Throwable atual = ex;
        while (atual.getCause() != null && atual.getCause() != atual) {
            atual = atual.getCause();
        }
        return atual;
    }
}
