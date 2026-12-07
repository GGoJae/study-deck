package com.ggojae.study_deck.category.exception;

import com.ggojae.study_deck.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum CategoryErrorCode implements ErrorCode {

    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 카테고리를 찾을 수 없습니다."),
    CATEGORY_NAME_DUPLICATED(HttpStatus.CONFLICT, "같은 이름의 카테고리가 존재합니다."),
    CATEGORY_HAS_SUBCATEGORIES(HttpStatus.CONFLICT, "하위에 서브카테고리가 존재합니다."),
    CATEGORY_NAME_INVALID(HttpStatus.BAD_REQUEST, "카테고리 이름이 올바르지 않습니다.")
    ;

    private final HttpStatus status;
    private final String message;

    @Override
    public String code() {
        return name();
    }

    @Override
    public HttpStatus status() {
        return status;
    }

    @Override
    public String message() {
        return message;
    }
}
