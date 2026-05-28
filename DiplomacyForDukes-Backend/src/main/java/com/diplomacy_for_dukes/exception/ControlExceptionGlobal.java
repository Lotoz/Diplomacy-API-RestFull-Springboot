package com.diplomacy_for_dukes.exception;

import com.diplomacy_for_dukes.dto.requests.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class ControlExceptionGlobal {

    // Excepciones Personalizadas
    @ExceptionHandler(PersonalizadeExceptions.class)
    public ResponseEntity<ErrorDto> manageExceptionGLobal(PersonalizadeExceptions ex) {
        int httpStatus = 400; // Por defecto Bad Request
        try {
            httpStatus = Integer.parseInt(ex.getCode());
        } catch (NumberFormatException e) {
            // Si por algún motivo el código no es un número, se queda en 400
        }
        return ResponseEntity.status(httpStatus)
                .body(ErrorDto.builder().code(ex.getCode()).message(ex.getMessage()).build());
    }

    // Manejo de errores de validación de los DTOs
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> handleValidationExceptions(MethodArgumentNotValidException ex) {
        // Extrae todos los mensajes de error de los campos que fallaron y los junta
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorDto.builder().code("400").message(errorMessage).build());
    }

    // Excepciones Generales (Para errores no controlados, siempre devolver un 500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDto> handleException(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ErrorDto.builder()
                        .code("500")
                        .message("Internal server error: " + ex.getMessage())
                        .build());
    }
}