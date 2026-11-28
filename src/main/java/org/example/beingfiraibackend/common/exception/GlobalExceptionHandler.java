package org.example.beingfiraibackend.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> handleResponseStatusException(
            ResponseStatusException exception,
            HttpServletRequest request
    ) {
        String path = request.getRequestURI();
        String queryString = request.getQueryString();
        String fullPath = (queryString != null) ? path + "?" + queryString : path;
        ErrorResponse response = new ErrorResponse(LocalDateTime.now(), exception.getStatusCode().value(), exception.getStatusCode().toString(), exception.getReason(), fullPath);
        return ResponseEntity.status(exception.getStatusCode()).body(response);
    }
}
