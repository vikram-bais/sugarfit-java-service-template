package com.sugarfit.template.dto;

public record ApiResponse<T>(
        String status,
        String requestId,
        T data
) {}
