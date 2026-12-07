// RegraDeNegocioException.java
package com.example.patricia.pedidosapi.shared.erro;

public class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}