package com.inventario.ti.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/** Centraliza as respostas HTTP para os erros mais comuns da API. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EquipamentoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(
            EquipamentoNaoEncontradoException ex) {
        // A exceção contém uma mensagem de negócio simples, sem detalhes técnicos.
        return respostaSimples(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(NumeroSerieDuplicadoException.class)
    public ResponseEntity<Map<String, String>> tratarNumeroSerieDuplicado(
            NumeroSerieDuplicadoException ex) {
        return respostaSimples(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarDadosInvalidos(
            MethodArgumentNotValidException ex) {
        // Guarda uma mensagem por campo, preservando a ordem em que os erros ocorreram.
        Map<String, String> camposInvalidos = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(erro ->
                camposInvalidos.putIfAbsent(
                        erro.getField(),
                        erro.getDefaultMessage() == null
                                ? "Valor inválido."
                                : erro.getDefaultMessage()));

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("erro", "Dados inválidos");
        corpo.put("campos", camposInvalidos);
        return ResponseEntity.badRequest().body(corpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> tratarCorpoInvalido(
            HttpMessageNotReadableException ex) {
        // Não devolve detalhes internos do parser ou do conteúdo recebido.
        return respostaSimples(HttpStatus.BAD_REQUEST, "Corpo da requisição inválido.");
    }

    private ResponseEntity<Map<String, String>> respostaSimples(
            HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("erro", mensagem));
    }
}
