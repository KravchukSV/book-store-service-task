package com.epam.rd.autocode.spring.project.exception;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Locale;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler({NotFoundException.class, NoResourceFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(Exception ex, Locale locale, Model model) {
        return buildErrorResponse("exception.not_found", HttpStatus.NOT_FOUND, ex, locale, model);
    }

    @ExceptionHandler({InsufficientBalanceException.class, AlreadyExistException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(Exception ex, Locale locale, Model model) {
        String key = ex instanceof InsufficientBalanceException
                ? "exception.insufficient_balance"
                : "exception.already_exist";

        return buildErrorResponse(key, HttpStatus.BAD_REQUEST, ex, locale, model);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, Locale locale, Model model) {
        return buildErrorResponse("exception.forbidden", HttpStatus.FORBIDDEN, ex, locale, model);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleAllUncaughtException(Exception ex, Locale locale, Model model) {
        return buildErrorResponse("exception.internal_error", HttpStatus.INTERNAL_SERVER_ERROR, ex, locale, model);
    }

    private String buildErrorResponse(String messageKey, HttpStatus status, Exception ex, Locale locale, Model model) {
        if (status.is5xxServerError()) {
            log.error("System error [{}]: {}", status.value(), ex.getMessage(), ex);
        } else {
            log.warn("Application error [{}]: {}", status.value(), ex.getMessage());
        }

        String message;
        try {
            message = messageSource.getMessage(messageKey, null, locale);
        } catch (Exception e) {
            log.error("Localization key '{}' missing for locale '{}'", messageKey, locale);
            message = "An error occurred. Please try again later.";
        }

        model.addAttribute("errorMessage", message);
        model.addAttribute("status", status.value());

        return "error/generic-error";
    }
}