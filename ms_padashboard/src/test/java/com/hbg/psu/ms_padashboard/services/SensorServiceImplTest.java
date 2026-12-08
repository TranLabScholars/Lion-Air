package com.hbg.psu.ms_padashboard.services;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.hbg.psu.ms_padashboard.controller.SensorController;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.hbg.psu.ms_padashboard.config.RateLimitFilter;
import com.hbg.psu.ms_padashboard.model.Sensor;
import com.hbg.psu.ms_padashboard.model.enums.SensorStatus;
import com.hbg.psu.ms_padashboard.model.enums.SensorType;
import com.hbg.psu.ms_padashboard.service.SensorService;

@WebMvcTest(
    controllers = SensorController.class,
    excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = RateLimitFilter.class))
class SensorControllerTest {

    private static final String BODY = """
            {"sensorName":"Stacks","sensorIndex":"325544","sensorType":"INDOOR","location":"Penn State"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SensorService sensorService;

    private Sensor sensor() {
        Instant now = Instant.now();
        return new Sensor("ABC123", "325544", "Stacks", SensorType.INDOOR, "123456ABCDEF",
            "Penn State", now, now, SensorStatus.ACTIVE);
    }

    @Test
    void saveReturnsTheSavedSensor() throws Exception {
        when(sensorService.createSensor(any(Sensor.class))).thenReturn(sensor());

        mockMvc.perform(post("/api/v1/sensors").contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sensorIndex").value("325544"));
    }

    @Test
    void saveDuplicateReturns409() throws Exception {
        when(sensorService.createSensor(any(Sensor.class)))
            .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, "already registered"));

        mockMvc.perform(post("/api/v1/sensors").contentType(MediaType.APPLICATION_JSON).content(BODY))
            .andExpect(status().isConflict());
    }

    @Test
    void removeReturns204() throws Exception {
        mockMvc.perform(put("/api/v1/sensors/325544"))
            .andExpect(status().isNoContent());

        verify(sensorService).removeSensor("325544");
    }

    @Test
    void removeMissingSensorReturns404() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "not found"))
            .when(sensorService).removeSensor("000000");

        mockMvc.perform(put("/api/v1/sensors/000000"))
            .andExpect(status().isNotFound());
    }

    @Test
    void findAllReturnsThePage() throws Exception {
        Instant now = Instant.now();
        List<Sensor> sensors = List.of(new Sensor("ABC123", "325544", "Stacks", SensorType.INDOOR,
            "123456ABCDEF", "Penn State", now, now, SensorStatus.ACTIVE));
        Page<Sensor> page = new PageImpl<>(sensors, PageRequest.of(0, 10), sensors.size());

        when(sensorService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/sensors").param("page", "0").param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].sensorName").value("Stacks"));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(sensorService).findAll(captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(10);
    }

    @Test
    void findByIdReturnsTheSensor() throws Exception {
        when(sensorService.findSensorById("ABC123")).thenReturn(Optional.of(sensor()));

        mockMvc.perform(get("/api/v1/sensors/ABC123"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.sensorIndex").value("325544"));
    }
}
