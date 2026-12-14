package com.focusday.focusdayapi.controller;

import com.focusday.focusdayapi.dto.VerseOfTheDayResponse;
import com.focusday.focusdayapi.service.YouVersionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/verse-of-the-day")
public class VerseOfTheDayController {
    private final YouVersionService youVersionService;

    public VerseOfTheDayController(YouVersionService youVersionService) {
        this.youVersionService = youVersionService;
    }

    @GetMapping
    public VerseOfTheDayResponse getVerseOfTheDay() {
        return youVersionService.getVerseOfTheDay();
    }
}
