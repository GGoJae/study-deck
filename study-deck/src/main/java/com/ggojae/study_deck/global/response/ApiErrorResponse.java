package com.ggojae.study_deck.global.response;

public record ApiErrorResponse(
        String code,
        String message
) {
}
