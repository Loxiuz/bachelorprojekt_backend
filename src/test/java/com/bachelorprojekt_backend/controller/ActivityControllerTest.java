package com.bachelorprojekt_backend.controller;

import com.bachelorprojekt_backend.dto.ActivityListItemResponse;
import com.bachelorprojekt_backend.service.ActivityService;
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

class ActivityControllerTest {
    private final ActivityService service = mock(ActivityService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ActivityController(service)).build();

    @Test
    void returnsFilteredActivityList() throws Exception {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID deviceId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        when(service.getActivities("events", "opened", 0, 50)).thenReturn(List.of(
                new ActivityListItemResponse(
                        id,
                        "EVENT",
                        Instant.parse("2026-01-01T10:00:00Z"),
                        deviceId,
                        "Door unit A",
                        "Main entrance (Ground floor)",
                        "DOOR_OPENED",
                        null
                )
        ));

        mvc.perform(get("/activities").param("tab", "events").param("q", "opened"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].category").value("EVENT"))
                .andExpect(jsonPath("$[0].deviceId").value(deviceId.toString()))
                .andExpect(jsonPath("$[0].event").value("DOOR_OPENED"));

        verify(service).getActivities("events", "opened", 0, 50);
    }

    @Test
    void usesDefaultTabAll() throws Exception {
        when(service.getActivities("all", null, 0, 50)).thenReturn(List.of());

        mvc.perform(get("/activities"))
                .andExpect(status().isOk());

        verify(service).getActivities("all", null, 0, 50);
    }

    @Test
    void forwardsPaginationParameters() throws Exception {
        when(service.getActivities("alarms", "door", 2, 25)).thenReturn(List.of());

        mvc.perform(get("/activities")
                        .param("tab", "alarms")
                        .param("q", "door")
                        .param("page", "2")
                        .param("size", "25"))
                .andExpect(status().isOk());

        verify(service).getActivities("alarms", "door", 2, 25);
    }
}

