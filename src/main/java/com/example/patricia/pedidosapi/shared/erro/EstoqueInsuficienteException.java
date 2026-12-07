// EstoqueInsuficienteException.java
package com.example.patricia.pedidosapi.shared.erro;

public class EstoqueInsuficienteException extends RuntimeException {
    public EstoqueInsuficienteException(String mensagem) {
        super(mensagem);
    }
}