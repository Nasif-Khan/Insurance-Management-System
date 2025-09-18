package com.idp.PolicyManagement.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class DuplicateAssignmentException extends Exception {
    public DuplicateAssignmentException(String message) {
        super(message);
    }
}
