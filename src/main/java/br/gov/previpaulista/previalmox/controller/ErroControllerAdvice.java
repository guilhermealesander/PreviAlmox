package br.gov.previpaulista.previalmox.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class ErroControllerAdvice {
    private static final Logger log = LoggerFactory.getLogger(ErroControllerAdvice.class);

    @ExceptionHandler(EntityNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String naoEncontrado(EntityNotFoundException exception, Model model) {
        model.addAttribute("mensagem", exception.getMessage());
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String erroInesperado(Exception exception, HttpServletRequest request, Model model) {
        String codigo = UUID.randomUUID().toString();
        log.error("Erro não tratado. codigo={}, metodo={}, uri={}", codigo, request.getMethod(), request.getRequestURI(), exception);
        model.addAttribute("mensagem", "Não foi possível concluir a operação. Código: " + codigo);
        return "error";
    }
}
