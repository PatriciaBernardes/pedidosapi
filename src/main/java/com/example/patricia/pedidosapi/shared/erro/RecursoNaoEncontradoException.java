// RecursoNaoEncontradoException.java
package com.example.patricia.pedidosapi.shared.erro;

public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}