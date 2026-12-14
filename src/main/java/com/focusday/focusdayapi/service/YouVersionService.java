package com.focusday.focusdayapi.service;

import com.focusday.focusdayapi.dto.VerseOfTheDayResponse;
import com.focusday.focusdayapi.exception.YouVersionNotConfiguredException;
import com.focusday.focusdayapi.exception.YouVersionUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class YouVersionService {
    private static final Logger logger = LoggerFactory.getLogger(YouVersionService.class);

    private final RestClient restClient;
    private final String appKey;
    private final int bibleId;
    private final String versionName;
    private final ZoneId timeZone;

    private LocalDate cachedDate;
    private VerseOfTheDayResponse cachedVerse;

    public YouVersionService(
            RestClient youVersionRestClient,
            @Value("${focusday.youversion.app-key}") String appKey,
            @Value("${focusday.youversion.bible-id}") int bibleId,
            @Value("${focusday.youversion.version-name}") String versionName,
            @Value("${focusday.youversion.time-zone}") String timeZone
    ) {
        this.restClient = youVersionRestClient;
        this.appKey = appKey;
        this.bibleId = bibleId;
        this.versionName = versionName;
        this.timeZone = ZoneId.of(timeZone);
    }

    public synchronized VerseOfTheDayResponse getVerseOfTheDay() {
        LocalDate today = LocalDate.now(timeZone);
        if (today.equals(cachedDate) && cachedVerse != null) {
            return cachedVerse;
        }
        if (appKey.isBlank()) {
            throw new YouVersionNotConfiguredException();
        }

        try {
            int dayOfYear = today.getDayOfYear();
            YouVersionDay day = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/verse-of-the-days/{day}")
                            .queryParam("language_ranges[]", "es")
                            .build(dayOfYear))
                    .header("X-YVP-App-Key", appKey)
                    .retrieve()
                    .body(YouVersionDay.class);

            if (day == null || day.passage_id() == null || day.passage_id().isBlank()) {
                throw new YouVersionUnavailableException(
                        new IllegalStateException("YouVersion no devolvió una referencia de versículo.")
                );
            }

            YouVersionPassage passage = restClient.get()
                    .uri("/bibles/{bibleId}/passages/{passageId}?format=text", bibleId, day.passage_id())
                    .header("X-YVP-App-Key", appKey)
                    .retrieve()
                    .body(YouVersionPassage.class);

            if (passage == null || passage.content() == null || passage.content().isBlank()) {
                throw new YouVersionUnavailableException(
                        new IllegalStateException("YouVersion no devolvió el texto del versículo.")
                );
            }

            String imageUrl = resolveImageUrl(day.image_id());
            String readMoreUrl = "https://www.bible.com/es/bible/%d/%s".formatted(bibleId, day.passage_id());
            cachedVerse = new VerseOfTheDayResponse(
                    passage.content().trim(),
                    passage.reference(),
                    versionName,
                    readMoreUrl,
                    imageUrl,
                    imageUrl
            );
            cachedDate = today;
            return cachedVerse;
        } catch (RestClientException exception) {
            throw new YouVersionUnavailableException(exception);
        }
    }

    private String resolveImageUrl(String imageId) {
        if (imageId == null || imageId.isBlank()) {
            return null;
        }

        try {
            YouVersionImage image = restClient.get()
                    .uri("/images/{imageId}", imageId)
                    .header("X-YVP-App-Key", appKey)
                    .retrieve()
                    .body(YouVersionImage.class);
            return image == null ? null : image.image_url();
        } catch (RestClientException exception) {
            logger.warn("No se pudo cargar la imagen del versículo diario desde YouVersion.", exception);
            return null;
        }
    }

    private record YouVersionDay(int day, String passage_id, String image_id) {
    }

    private record YouVersionPassage(String id, String content, String reference) {
    }

    private record YouVersionImage(String id, String image_url) {
    }
}
