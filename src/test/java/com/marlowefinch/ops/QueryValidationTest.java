package com.marlowefinch.ops;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** TODO-232: query parameter validation on every endpoint. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class QueryValidationTest {

    private static final String FROM_MSG = "from must be an ISO date (YYYY-MM-DD)";
    private static final String TO_MSG = "to must be an ISO date (YYYY-MM-DD)";
    private static final String ORDER_MSG = "from must be on or before to";
    private static final String SPAN_MSG = "the range may span at most 366 days";
    private static final String LIMIT_MSG = "limit must be an integer between 1 and 500";

    private static final String[] DATE_ENDPOINTS = {
        "/api/kpis", "/api/deliveries/on-time", "/api/deliveries/late", "/api/tickets/by-category"
    };

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/api/kpis", "/api/deliveries/on-time", "/api/deliveries/late", "/api/tickets/by-category"})
    void malformedFromIsRejectedOnEveryEndpoint(String path) throws Exception {
        mvc.perform(get(path).param("from", "next-tuesday"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0]").value(FROM_MSG));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/kpis", "/api/deliveries/on-time", "/api/deliveries/late", "/api/tickets/by-category"})
    void malformedToIsRejectedOnEveryEndpoint(String path) throws Exception {
        mvc.perform(get(path).param("to", "2026-13-45"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0]").value(TO_MSG));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/kpis", "/api/deliveries/on-time", "/api/deliveries/late", "/api/tickets/by-category"})
    void fromAfterToIsRejectedOnEveryEndpoint(String path) throws Exception {
        mvc.perform(get(path).param("from", "2026-09-21").param("to", "2026-09-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0]").value(ORDER_MSG));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/kpis", "/api/deliveries/on-time", "/api/deliveries/late", "/api/tickets/by-category"})
    void a367DayRangeIsRejectedOnEveryEndpoint(String path) throws Exception {
        mvc.perform(get(path).param("from", "2026-01-01").param("to", "2027-01-03"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0]").value(SPAN_MSG));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/kpis", "/api/deliveries/on-time", "/api/deliveries/late", "/api/tickets/by-category"})
    void a366DayRangeIsAcceptedOnEveryEndpoint(String path) throws Exception {
        mvc.perform(get(path).param("from", "2026-01-01").param("to", "2027-01-02"))
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "501", "99999999", "abc", "1.5"})
    void invalidLimitIsRejectedWithTheErrorsBody(String limit) throws Exception {
        mvc.perform(get("/api/deliveries/late").param("limit", limit))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(1)))
                .andExpect(jsonPath("$.errors[0]").value(LIMIT_MSG));
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "500", "20"})
    void validLimitIsAccepted(String limit) throws Exception {
        mvc.perform(get("/api/deliveries/late").param("limit", limit))
                .andExpect(status().isOk());
    }

    @Test
    void severalProblemsProduceSeveralErrors() throws Exception {
        mvc.perform(get("/api/deliveries/late").param("from", "next-tuesday").param("limit", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[0]").value(FROM_MSG))
                .andExpect(jsonPath("$.errors[1]").value(LIMIT_MSG));
    }

    @Test
    void bothDatesMalformedGiveTwoErrors() throws Exception {
        mvc.perform(get("/api/kpis").param("from", "x").param("to", "y"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors", hasSize(2)))
                .andExpect(jsonPath("$.errors[0]").value(FROM_MSG))
                .andExpect(jsonPath("$.errors[1]").value(TO_MSG));
    }

    @Test
    void blankParametersFallBackToDefaults() throws Exception {
        mvc.perform(get("/api/deliveries/late").param("from", "").param("to", "").param("limit", ""))
                .andExpect(status().isOk());
    }

    @Test
    void validRequestStillReturns200() throws Exception {
        for (String path : DATE_ENDPOINTS) {
            mvc.perform(get(path).param("from", "2026-09-01").param("to", "2026-09-21"))
                    .andExpect(status().isOk());
        }
        mvc.perform(get("/api/deliveries/late").param("from", "2026-09-01").param("to", "2026-09-21").param("limit", "5"))
                .andExpect(status().isOk());
    }

    @Test
    void requestWithNoParametersStillReturns200() throws Exception {
        for (String path : DATE_ENDPOINTS) {
            mvc.perform(get(path)).andExpect(status().isOk());
        }
    }
}
