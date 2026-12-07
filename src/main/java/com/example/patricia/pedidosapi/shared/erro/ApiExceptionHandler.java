package com.example.patricia.pedidosapi.shared.erro;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail naoEncontrado(RecursoNaoEncontradoException ex) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), "recurso-nao-encontrado");
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    public ProblemDetail regraDeNegocio(RegraDeNegocioException ex) {
        return problema(HttpStatus.CONFLICT, "Regra de negócio violada", ex.getMessage(), "regra-de-negocio");
    }

    @ExceptionHandler(IdempotenciaConflitanteException.class)
    public ProblemDetail idempotencia(IdempotenciaConflitanteException ex) {
        return problema(HttpStatus.CONFLICT, "Chave de idempotência já utilizada", ex.getMessage(), "idempotencia-conflitante");
    }

    @ExceptionHandler(EstoqueInsuficienteException.class)
    public ProblemDetail estoque(EstoqueInsuficienteException ex) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Estoque insuficiente", ex.getMessage(), "estoque-insuficiente");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail requisicaoInvalida(IllegalArgumentException ex) {
        return problema(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage(), "requisicao-invalida");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validacao(MethodArgumentNotValidException ex) {
        Map<String, String> campos = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        erro -> erro.getField(),
                        erro -> erro.getDefaultMessage() == null ? "valor inválido" : erro.getDefaultMessage(),
                        (a, b) -> a));

        ProblemDetail problem = problema(HttpStatus.BAD_REQUEST,
                "Erro de validação", "Um ou mais campos estão inválidos", "validacao");
        problem.setProperty("campos", campos);
        return problem;
    }

    private ProblemDetail problema(HttpStatus status, String titulo, String detalhe, String slug) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detalhe);
        problem.setTitle(titulo);
        problem.setType(URI.create("https://pedidosapi.dev/erros/" + slug));
        return problem;
    }
}