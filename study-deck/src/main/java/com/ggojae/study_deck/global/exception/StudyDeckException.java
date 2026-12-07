package com.ggojae.study_deck.global.exception;

import lombok.Getter;

@Getter
public class StudyDeckException extends RuntimeException{

    private final ErrorCode errorCode;

    public StudyDeckException(ErrorCode errorCode) {
        super(errorCode.message());
        this.errorCode = errorCode;
    }
}
