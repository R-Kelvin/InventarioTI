package com.inventario.ti.exception;

public class EquipamentoNaoEncontradoException extends RuntimeException {

    public EquipamentoNaoEncontradoException(Long id) {
        super("Equipamento com ID " + id + " não encontrado.");
    }
}
