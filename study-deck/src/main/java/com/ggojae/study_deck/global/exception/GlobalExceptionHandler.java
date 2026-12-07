package com.ggojae.study_deck.global.exception;

import com.ggojae.study_deck.global.response.ApiErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StudyDeckException.class)
    public ResponseEntity<ApiErrorResponse> handleStudyDeckException(StudyDeckException ex) {
        ErrorCode error = ex.getErrorCode();

        return ResponseEntity.status(error.status())
                .body(new ApiErrorResponse(error.code(), error.message()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        String message = ex.getBindingResult().getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("요청 값이 올바르지 않습니다.");

        return ResponseEntity.badRequest()
                .body(new ApiErrorResponse("INVALID_INPUT", message));
    }
}
