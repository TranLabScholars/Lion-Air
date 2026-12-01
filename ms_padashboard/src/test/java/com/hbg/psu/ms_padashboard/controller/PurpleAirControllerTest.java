package com.hbg.psu.ms_padashboard.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.web.servlet.MockMvc;

import com.hbg.psu.ms_padashboard.config.RateLimitFilter;

@WebMvcTest(
    controllers = PurpleAirController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = RateLimitFilter.class))
class PurpleAirControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void invalidFieldsParameterReturns400() throws Exception {
        mockMvc.perform(get("/api/v1/purpleair/sensors/12345").param("fields", "name;drop"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.description").exists());
    }

    @Test
    void missingServerKeyReturns503() throws Exception {
        mockMvc.perform(get("/api/v1/purpleair/sensors/12345").param("fields", "name"))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.description").exists());
    }

    @Test
    void nonNumericSensorIndexIsNotRouted() throws Exception {
        mockMvc.perform(get("/api/v1/purpleair/sensors/abc"))
            .andExpect(status().isNotFound());
    }
}
