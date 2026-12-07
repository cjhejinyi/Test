package com.faultrc;

import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FaultRcApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createFault_returnsFaultWithOpenStatus() throws Exception {
        Map<String, Object> body = Map.of(
                "title", "构建失败",
                "severity", "P0",
                "source", "ci",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "alice"
        );

        MvcResult result = mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("open"))
                .andExpect(jsonPath("$.data.severity").value("P0"))
                .andExpect(jsonPath("$.data.source").value("ci"))
                .andExpect(jsonPath("$.data.reportedBy").value("alice"))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.id").value(org.hamcrest.Matchers.startsWith("F-")))
                .andExpect(jsonPath("$.requestId").exists())
                .andReturn();

        assertThat(result.getResponse().getContentAsString()).contains("\"status\":\"open\"");
    }

    @Test
    void createFault_invalidSeverity_returns400() throws Exception {
        Map<String, Object> body = Map.of(
                "title", "构建失败",
                "severity", "P9",
                "source", "ci",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "alice"
        );

        mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SEVERITY"));
    }

    @Test
    void listFaults_returnsPagedData() throws Exception {
        Map<String, Object> createBody = Map.of(
                "title", "构建失败",
                "severity", "P0",
                "source", "ci",
                "occurredAt", "2026-12-07T10:00:00Z",
                "reportedBy", "alice"
        );
        mockMvc.perform(post("/faults")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createBody)))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/faults").param("page", "1").param("pageSize", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.total").isNumber())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(20));
    }
}
