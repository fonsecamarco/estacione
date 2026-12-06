package com.estacione.exception;

import com.estacione.dto.ErroResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarEmailJaCadastrado(EmailJaCadastradoException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(PlacaJaCadastradaException.class)
    public ResponseEntity<ErroResponseDTO> tratarPlacaJaCadastrada(PlacaJaCadastradaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(ClienteNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarClienteNaoEncontrado(ClienteNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(ClienteComVeiculosException.class)
    public ResponseEntity<ErroResponseDTO> tratarClienteComVeiculos(ClienteComVeiculosException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(VeiculoNaoEncontradoException.class)
    public ResponseEntity<ErroResponseDTO> tratarVeiculoNaoEncontrado(VeiculoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(PermanenciaNaoEncontradaException.class)
    public ResponseEntity<ErroResponseDTO> tratarPermanenciaNaoEncontrada(PermanenciaNaoEncontradaException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(PermanenciaJaAbertaException.class)
    public ResponseEntity<ErroResponseDTO> tratarPermanenciaJaAberta(PermanenciaJaAbertaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(PermanenciaJaFinalizadaException.class)
    public ResponseEntity<ErroResponseDTO> tratarPermanenciaJaFinalizada(PermanenciaJaFinalizadaException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErroResponseDTO(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroResponseDTO> tratarValidacao(MethodArgumentNotValidException ex) {
        StringBuilder mensagem = new StringBuilder();

        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {
            mensagem.append(erro.getField())
                    .append(": ")
                    .append(erro.getDefaultMessage())
                    .append("; ");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroResponseDTO(mensagem.toString()));
    }
}
