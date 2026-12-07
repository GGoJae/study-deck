package com.ggojae.study_deck.global.exception;

import com.ggojae.study_deck.global.response.ApiErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StudyDeckException.class)
    public ResponseEntity<ApiErrorResponse> handleStudyDeckException(StudyDeckException ex) {
        ErrorCode error = ex.getErrorCode();

        return ResponseEntity.status(error.status())
                .body(new ApiErrorResponse(error.code(), error.message()));
    }
}
