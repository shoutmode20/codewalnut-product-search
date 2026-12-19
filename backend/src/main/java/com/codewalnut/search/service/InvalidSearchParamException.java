package com.codewalnut.search.service;

public class InvalidSearchParamException extends RuntimeException {
    public InvalidSearchParamException(String message) {
        super(message);
    }
}

