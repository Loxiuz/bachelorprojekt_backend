package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.DeviceEventListItemResponse;
import com.bachelorprojekt_backend.service.DeviceEventService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DeviceEventControllerTest {
    private final DeviceEventService service = mock(DeviceEventService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new DeviceEventController(service)).build();

    @Test
    void returnsEventList() throws Exception {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(service.getEvents()).thenReturn(List.of(
                new DeviceEventListItemResponse(id, "Main entrance (Ground floor)",
                        Instant.parse("2026-01-01T10:00:00Z"), "DOOR_OPENED")
        ));

        mvc.perform(get("/events/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].where").value("Main entrance (Ground floor)"))
                .andExpect(jsonPath("$[0].when").value("2026-01-01T10:00:00Z"))
                .andExpect(jsonPath("$[0].scenario").value("DOOR_OPENED"));

        verify(service).getEvents();
    }
}
