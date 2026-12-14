package com.focusday.focusdayapi;

import com.focusday.focusdayapi.repository.TaskRepository;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void clearTasks() {
        taskRepository.deleteAll();
    }

    @Test
    void createsListsUpdatesAndDeletesTask() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "titulo", "Preparar entrega",
                "estado", "pendiente",
                "descripcion", "Revisar el proyecto",
                "fecha", "2026-12-20",
                "prioridad", "alta"
        ));

        String response = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo", is("Preparar entrega")))
                .andExpect(jsonPath("$.estado", is("pendiente")))
                .andExpect(jsonPath("$.prioridad", is("alta")))
                .andReturn()
                .getResponse()
                .getContentAsString();
        long id = objectMapper.readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id", is((int) id)));

        String updatedBody = objectMapper.writeValueAsString(Map.of(
                "titulo", "Preparar entrega final",
                "estado", "en-proceso",
                "descripcion", "Revisar todo",
                "fecha", "2026-12-21",
                "prioridad", "media"
        ));
        mockMvc.perform(put("/api/tasks/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado", is("en-proceso")));

        mockMvc.perform(delete("/api/tasks/{id}", id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", is(0)));
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "titulo", " ",
                "estado", "pendiente",
                "fecha", "2026-12-20",
                "prioridad", "alta"
        ));

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.titulo", is("El título no puede estar vacío")));
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingTask() throws Exception {
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "titulo", "Tarea",
                "estado", "pendiente",
                "fecha", "2026-12-20",
                "prioridad", "alta"
        ));

        mockMvc.perform(put("/api/tasks/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void allowsConfiguredFrontendOriginForCorsPreflight() throws Exception {
        mockMvc.perform(options("/api/tasks")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5500"));
    }
}
