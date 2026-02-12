package com.sugarfit.template.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;

import static com.sugarfit.template.constant.ErrorConstants.ERR_METHOD_NOT_ALLOWED;
import static com.sugarfit.template.constant.ErrorConstants.ERR_VALIDATION_ERROR;
import static com.sugarfit.template.constant.ErrorConstants.ERR_INVALID_TYPE;
import static com.sugarfit.template.constant.ErrorConstants.ERR_INVALID_PAYLOAD;
import static com.sugarfit.template.constant.ErrorConstants.ERR_NOT_FOUND;
import static com.sugarfit.template.constant.ErrorConstants.ERR_INTERNAL_ERROR;


@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(
            MethodArgumentNotValidException ex) {

        List<FieldErrorDetail> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldErrorDetail(
                        error.getField(),
                        error.getDefaultMessage()
                ))
                .toList();

        ErrorResponse response = new ErrorResponse(
                ERR_VALIDATION_ERROR,
                "Invalid request",
                fieldErrors
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(
            HttpMessageNotReadableException ex) {

        if (ex.getCause() instanceof InvalidFormatException invalidEx) {

            String fieldName = invalidEx.getPath().get(0).getFieldName();

            ErrorResponse response = new ErrorResponse(
                    ERR_INVALID_TYPE,
                    "Invalid data type for field: " + fieldName,
                    null
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        ErrorResponse response = new ErrorResponse(
                ERR_INVALID_PAYLOAD,
                "Request body is missing or malformed",
                null
        );

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex) {

        ErrorResponse response = new ErrorResponse(
                ERR_METHOD_NOT_ALLOWED,
                "HTTP method not supported",
                null
        );

        return ResponseEntity.status(405).body(response);
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            NoHandlerFoundException ex) {

        ErrorResponse response = new ErrorResponse(
                ERR_NOT_FOUND,
                "Resource not found",
                null
        );

        return ResponseEntity.status(404).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {

        return ResponseEntity.internalServerError()
                .body(new ErrorResponse(ERR_INTERNAL_ERROR, "Unexpected error occurred", null));
    }
    
}
