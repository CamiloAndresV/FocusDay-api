package com.focusday.focusdayapi.service;

import com.focusday.focusdayapi.dto.VerseOfTheDayResponse;
import com.focusday.focusdayapi.exception.YouVersionNotConfiguredException;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class YouVersionServiceTests {
    @Test
    void fetchesAndCachesSpanishVerseAndImage() {
        RestClient.Builder clientBuilder = RestClient.builder()
                .baseUrl("https://api.youversion.com/v1");
        MockRestServiceServer server = MockRestServiceServer.bindTo(clientBuilder).build();
        int dayOfYear = LocalDate.now(ZoneId.of("America/Bogota")).getDayOfYear();

        server.expect(request -> {
                    assertEquals("/v1/verse-of-the-days/" + dayOfYear, request.getURI().getPath());
                    assertTrue(request.getURI().getQuery().contains("language_ranges"));
                })
                .andExpect(header("X-YVP-App-Key", "test-app-key"))
                .andRespond(withSuccess(
                        "{\"day\":" + dayOfYear + ",\"passage_id\":\"PHP.4.13\",\"image_id\":\"img-token\"}",
                        MediaType.APPLICATION_JSON
                ));
        server.expect(request -> assertEquals(
                        "/v1/bibles/147/passages/PHP.4.13",
                        request.getURI().getPath()
                ))
                .andExpect(header("X-YVP-App-Key", "test-app-key"))
                .andRespond(withSuccess(
                        "{\"id\":\"PHP.4.13\",\"content\":\"Todo lo puedo en Cristo.\",\"reference\":\"Filipenses 4:13\"}",
                        MediaType.APPLICATION_JSON
                ));
        server.expect(request -> assertEquals("/v1/images/img-token", request.getURI().getPath()))
                .andExpect(header("X-YVP-App-Key", "test-app-key"))
                .andRespond(withSuccess(
                        "{\"id\":\"img-token\",\"image_url\":\"https://cdn.youversion.com/images/verse.jpg\"}",
                        MediaType.APPLICATION_JSON
                ));

        YouVersionService service = new YouVersionService(
                clientBuilder.build(), "test-app-key", 147, "RVR1960", "America/Bogota"
        );
        VerseOfTheDayResponse verse = service.getVerseOfTheDay();

        assertEquals("Todo lo puedo en Cristo.", verse.text());
        assertEquals("Filipenses 4:13", verse.reference());
        assertEquals("RVR1960", verse.version());
        assertEquals("https://www.bible.com/es/bible/147/PHP.4.13", verse.readMoreUrl());
        assertEquals("https://cdn.youversion.com/images/verse.jpg", verse.imageUrl());
        assertEquals(verse.imageUrl(), verse.downloadUrl());

        assertEquals(verse, service.getVerseOfTheDay());
        server.verify();
    }

    @Test
    void requiresAnAppKeyBeforeCallingYouVersion() {
        YouVersionService service = new YouVersionService(
                RestClient.builder().build(), "", 147, "RVR1960", "America/Bogota"
        );

        assertThrows(YouVersionNotConfiguredException.class, service::getVerseOfTheDay);
    }
}
