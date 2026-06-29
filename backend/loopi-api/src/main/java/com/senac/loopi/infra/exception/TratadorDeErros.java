package com.senac.loopi.infra.exception;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class TratadorDeErros {

    // Erro 404 (ID não encontrado)
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity tratarErro404() {
        return ResponseEntity.notFound().build();
    }

    // Trata os erros do @Valid (campos em branco ou senhas curtas no JSON)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity tratarErroValidacaoFormulario(MethodArgumentNotValidException ex) {
        List<FieldError> erros = ex.getFieldErrors();
        return ResponseEntity.badRequest().body(erros.stream().map(DadosErroCampo::new).toList());
    }

    // Captura o "E-mail já cadastrado" direto da restrição do Banco de Dados
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity tratarErroDeDuplicidadeBanco(DataIntegrityViolationException ex) {
        // Mensagem amigável para o Front-end exibir no Modal/Alerta
        String mensagemAmigavel = "Conflito de dados: Este e-mail ou registro já está em uso no sistema.";
        return ResponseEntity.badRequest().body(new DadosErroGeral(mensagemAmigavel));
    }

    // Trata erros de regras de negócio (Lançados manualmente nos Services)
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity tratarErroRegraDeNegocio(RuntimeException ex){
        return ResponseEntity.badRequest().body(new DadosErroGeral(ex.getMessage()));
    }

    // --- DTOs internos para formatar a resposta ---

    private record DadosErroGeral(String erro) {}

    private record DadosErroCampo(String campo, String mensagem) {
        public DadosErroCampo(FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }
}