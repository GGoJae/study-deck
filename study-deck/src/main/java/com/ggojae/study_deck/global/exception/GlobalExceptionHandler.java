package com.ggojae.study_deck.global.exception;

import com.ggojae.study_deck.category.exception.CategoryErrorCode;
import com.ggojae.study_deck.global.response.ApiErrorResponse;
import com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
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
                .body(new ApiErrorResponse(error.code(), ex.getMessage()));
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


    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleException(DataIntegrityViolationException ex) {
        if (isCategoryNameDuplicate(ex)) {
            CategoryErrorCode error = CategoryErrorCode.CATEGORY_NAME_DUPLICATED;

            return ResponseEntity.status(error.status())
                    .body(new ApiErrorResponse(error.code(), error.message()));
        }

        if (isSubcategoryNameDuplicate(ex)) {
            SubcategoryErrorCode error = SubcategoryErrorCode.SUBCATEGORY_NAME_DUPLICATED;

            return ResponseEntity.status(error.status())
                    .body(new ApiErrorResponse(error.code(), error.message()));
        }

        return ResponseEntity.internalServerError()
                .body(new ApiErrorResponse("INTERNAL_SERVER_ERROR", "서버 오류가 발생했습니다."));
    }

    private boolean isCategoryNameDuplicate(DataIntegrityViolationException ex) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return "23505".equals(violation.getSQLState())
                        && "uk_category_name".equals(violation.getConstraintName());
            }
        }
        return false;
    }

    private boolean isSubcategoryNameDuplicate(DataIntegrityViolationException ex) {
        for (Throwable cause = ex.getCause(); cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return "23505".equals(violation.getSQLState())
                        && "uk_subcategory_category_name".equals(violation.getConstraintName());
            }
        }
        return false;
    }
}
