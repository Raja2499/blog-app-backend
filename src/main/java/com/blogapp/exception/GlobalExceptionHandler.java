package com.blogapp.exception;

import com.blogapp.dto.ApiResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @Autowired
    private MessageSource messageSource;

    @ExceptionHandler(CustomException.class)
    public ApiResponse<?> handleCustomException(CustomException ex, HttpServletResponse httpResponse) {

        httpResponse.setStatus(ex.getHttpStatus().value());

        String message = messageSource.getMessage(ex.getErrorCode(), ex.getArgs(),
                LocaleContextHolder.getLocale());

        return ApiResponse.builder()
                .status("ERROR")
                .errorMessage(message)
                .statusCode(ex.getHttpStatus().value())
                .build();
    }

    @ExceptionHandler(AuthenticationException.class)
    public ApiResponse<?> handleAuthException(AuthenticationException ex, HttpServletResponse httpResponse) {

        httpResponse.setStatus(HttpStatus.UNAUTHORIZED.value());

        return ApiResponse.builder()
                .status("ERROR")
                .statusCode(401)
                .errorMessage("Invalid username or password.")
                .build();
    }
}
