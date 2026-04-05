package com.epam.rd.autocode.spring.project.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidationExceptions(MethodArgumentNotValidException ex, Model model) {
        log.warn("Validation failed: {} errors found", ex.getBindingResult().getErrorCount());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errors.put(error.getField(), error.getDefaultMessage());
            log.debug("Field '{}' error: {}", error.getField(), error.getDefaultMessage());
        });

        model.addAttribute("errors", errors);
        return "error/validation-error";
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NotFoundException ex, Locale locale, Model model) {
        log.warn("Resource not found exception: {}", ex.getMessage());

        String message = messageSource.getMessage("exception.not_found", null, locale);
        model.addAttribute("errorMessage", message);
        model.addAttribute("status", HttpStatus.NOT_FOUND.value());
        return "error/generic-error";
    }

    @ExceptionHandler(InsufficientBalanceException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInsufficientBalance(InsufficientBalanceException ex, Locale locale, Model model) {
        log.warn("Business logic error: Insufficient balance");

        String message = messageSource.getMessage("exception.insufficient_balance", null, locale);
        model.addAttribute("errorMessage", message);
        return "error/generic-error";
    }

    @ExceptionHandler(AlreadyExistException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleAlreadyExist(AlreadyExistException ex, Locale locale, Model model) {
        log.warn("Conflict error: Resource already exists");

        String message = messageSource.getMessage("exception.already_exist", null, locale);
        model.addAttribute("errorMessage", message);
        return "error/generic-error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleAllUncaughtException(Exception ex, Model model) {
        log.error("UNEXPECTED SYSTEM ERROR: ", ex);

        model.addAttribute("errorMessage", "An internal server error occurred. Please contact support.");
        return "error/generic-error";
    }
}