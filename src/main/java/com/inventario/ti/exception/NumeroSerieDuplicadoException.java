package com.inventario.ti.exception;

public class NumeroSerieDuplicadoException extends RuntimeException {

    public NumeroSerieDuplicadoException(String numeroSerie) {
        super("O número de série '" + numeroSerie + "' já está cadastrado.");
    }
}
