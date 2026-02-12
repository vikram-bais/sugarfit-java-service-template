package com.sugarfit.template.exception;

public record FieldErrorDetail(
        String field,
        String message
) {}
