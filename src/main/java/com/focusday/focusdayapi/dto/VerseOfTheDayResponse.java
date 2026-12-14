package com.focusday.focusdayapi.dto;

public record VerseOfTheDayResponse(
        String text,
        String reference,
        String version,
        String readMoreUrl,
        String imageUrl,
        String downloadUrl
) {
}
