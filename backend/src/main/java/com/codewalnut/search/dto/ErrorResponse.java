package com.codewalnut.search.dto;

public record ErrorResponse(
        int status,
        String error,
        String message
) {
}

