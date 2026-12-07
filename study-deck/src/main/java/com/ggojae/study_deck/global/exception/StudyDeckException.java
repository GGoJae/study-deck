package com.ggojae.study_deck.global.exception;

import lombok.Getter;

@Getter
public class StudyDeckException extends RuntimeException{

    private final ErrorCode errorCode;

    public StudyDeckException(ErrorCode errorCode) {
        this(errorCode, errorCode.message());
    }

    public StudyDeckException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

}
