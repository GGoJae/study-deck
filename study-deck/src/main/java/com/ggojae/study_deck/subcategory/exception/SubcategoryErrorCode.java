package com.ggojae.study_deck.subcategory.exception;

import com.ggojae.study_deck.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
public enum SubcategoryErrorCode implements ErrorCode {

    SUBCATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "해당 서브카테고리를 찾을 수 없습니다."),
    SUBCATEGORY_NAME_DUPLICATED(HttpStatus.CONFLICT, "같은 카테고리 안에 같은 이름의 서브카테고리가 이미 존재합니다."),
    SUBCATEGORY_NAME_INVALID(HttpStatus.BAD_REQUEST, "서브카테고리 이름이 올바르지 않습니다."),
    SUBCATEGORY_PARENT_REQUIRED(HttpStatus.BAD_REQUEST, "서브카테고리는 상위 카테고리가 필요합니다."),
    SUBCATEGORY_HAS_CARDS(HttpStatus.CONFLICT, "하위에 카드가 존재합니다.")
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
