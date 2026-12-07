// IdempotenciaConflitanteException.java
package com.example.patricia.pedidosapi.shared.erro;

public class IdempotenciaConflitanteException extends RuntimeException {
    public IdempotenciaConflitanteException(String mensagem) {
        super(mensagem);
    }
}