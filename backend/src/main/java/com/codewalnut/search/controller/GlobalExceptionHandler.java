package com.codewalnut.search.controller;

import com.codewalnut.search.dto.ErrorResponse;
import com.codewalnut.search.service.InvalidSearchParamException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidSearchParamException.class)
    public ResponseEntity<ErrorResponse> handleInvalidSearchParam(InvalidSearchParamException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(400, "Bad Request", ex.getMessage()));
    }
}

