package com.college.studentmark.controller;

import com.college.studentmark.dto.StudentMarkDTO;
import com.college.studentmark.repository.MarkRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration tests for MarkController using MockMvc.
 * Tests the full request/response cycle with an H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MarkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MarkRepository markRepository;

    private static final String API_BASE = "/api/v1/marks";

    @BeforeEach
    void setUp() {
        markRepository.deleteAll();
    }

    // ---- Helper: create a valid DTO JSON ----
    private String validDTOJson() throws Exception {
        StudentMarkDTO dto = new StudentMarkDTO(null, "Alice Johnson", "Mathematics", 85,
                LocalDate.of(2026, 3, 15));
        return objectMapper.writeValueAsString(dto);
    }

    // ---- POST tests ----

    @Test
    @DisplayName("POST /api/v1/marks → 201 with Location header")
    void post_validMark_returns201WithLocationHeader() throws Exception {
        mockMvc.perform(post(API_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validDTOJson()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/marks/")))
                .andExpect(jsonPath("$.studentId").isNumber())
                .andExpect(jsonPath("$.studentName").value("Alice Johnson"))
                .andExpect(jsonPath("$.marks").value(85));
    }

    @Test
    @DisplayName("POST with invalid marks (101) → 400 with fieldErrors")
    void post_invalidMarks_returns400WithFieldErrors() throws Exception {
        StudentMarkDTO dto = new StudentMarkDTO(null, "Test Student", "Math", 101,
                LocalDate.of(2026, 3, 15));

        mockMvc.perform(post(API_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").exists())
                .andExpect(jsonPath("$.fieldErrors", hasKey("marks")));
    }

    // ---- GET list tests ----

    @Test
    @DisplayName("GET /api/v1/marks → 200 with list")
    void get_list_returns200() throws Exception {
        // Add a record first
        mockMvc.perform(post(API_BASE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(validDTOJson()));

        mockMvc.perform(get(API_BASE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // ---- GET by ID tests ----

    @Test
    @DisplayName("GET /api/v1/marks/{id} with missing ID → 404")
    void get_missingId_returns404() throws Exception {
        mockMvc.perform(get(API_BASE + "/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("not found")));
    }

    // ---- PUT tests ----

    @Test
    @DisplayName("PUT /api/v1/marks/{id} → 200")
    void put_validUpdate_returns200() throws Exception {
        // Create a record
        MvcResult result = mockMvc.perform(post(API_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validDTOJson()))
                .andReturn();

        // Extract the created ID (readTree because studentId is READ_ONLY on deserialization)
        String responseBody = result.getResponse().getContentAsString();
        int createdId = objectMapper.readTree(responseBody).get("studentId").asInt();

        // Update it (also verifies path ID wins even if body contains a different studentId)
        String updateJson = "{\"studentId\":9999,\"studentName\":\"Alice Updated\",\"subject\":\"Physics\",\"marks\":90,\"examDate\":\"2026-04-10\"}";

        mockMvc.perform(put(API_BASE + "/" + createdId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(createdId))
                .andExpect(jsonPath("$.studentName").value("Alice Updated"))
                .andExpect(jsonPath("$.subject").value("Physics"))
                .andExpect(jsonPath("$.marks").value(90));
    }

    // ---- DELETE tests ----

    @Test
    @DisplayName("DELETE /api/v1/marks/{id} → 204, then GET → 404")
    void delete_thenGet_returns404() throws Exception {
        // Create a record
        MvcResult result = mockMvc.perform(post(API_BASE)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validDTOJson()))
                .andReturn();

        int createdId = objectMapper.readTree(
                result.getResponse().getContentAsString()).get("studentId").asInt();

        // Delete it — should return 204
        mockMvc.perform(delete(API_BASE + "/" + createdId))
                .andExpect(status().isNoContent());

        // GET the deleted ID — should return 404
        mockMvc.perform(get(API_BASE + "/" + createdId))
                .andExpect(status().isNotFound());
    }

    // ---- Non-numeric ID test ----

    @Test
    @DisplayName("GET /api/v1/marks/abc (non-numeric ID) → 400")
    void get_nonNumericId_returns400() throws Exception {
        mockMvc.perform(get(API_BASE + "/abc"))
                .andExpect(status().isBadRequest());
    }

    // ---- Report endpoint tests ----

    @Test
    @DisplayName("GET /api/v1/marks/reports/threshold?minMarks=60 → 200")
    void reportThreshold_returns200() throws Exception {
        // Add records
        mockMvc.perform(post(API_BASE).contentType(MediaType.APPLICATION_JSON).content(validDTOJson()));

        mockMvc.perform(get(API_BASE + "/reports/threshold")
                        .param("minMarks", "60"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/marks/reports/subject?subject=Mathematics → 200")
    void reportSubject_returns200() throws Exception {
        mockMvc.perform(post(API_BASE).contentType(MediaType.APPLICATION_JSON).content(validDTOJson()));

        mockMvc.perform(get(API_BASE + "/reports/subject")
                        .param("subject", "Mathematics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("GET /api/v1/marks/reports/top?limit=3 → 200")
    void reportTopScorers_returns200() throws Exception {
        mockMvc.perform(post(API_BASE).contentType(MediaType.APPLICATION_JSON).content(validDTOJson()));

        mockMvc.perform(get(API_BASE + "/reports/top")
                        .param("limit", "3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ---- Invalid report param tests ----

    @Test
    @DisplayName("GET /api/v1/marks/reports/threshold?minMarks=abc → 400")
    void reportThreshold_invalidParam_returns400() throws Exception {
        mockMvc.perform(get(API_BASE + "/reports/threshold")
                        .param("minMarks", "abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/marks/reports/top?limit=0 → 400")
    void reportTopScorers_limitZero_returns400() throws Exception {
        mockMvc.perform(get(API_BASE + "/reports/top")
                        .param("limit", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /api/v1/marks/reports/subject?subject= (blank) → 400")
    void reportSubject_blankSubject_returns400() throws Exception {
        mockMvc.perform(get(API_BASE + "/reports/subject")
                        .param("subject", ""))
                .andExpect(status().isBadRequest());
    }
}
