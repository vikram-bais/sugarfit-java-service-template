package com.sugarfit.template.exception;

import java.util.List;

public record ErrorResponse(
        String errorCode,
        String message,
        List<FieldErrorDetail> errors
) {}
