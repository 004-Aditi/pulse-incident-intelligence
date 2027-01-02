
package com.pulse.controller;

import com.pulse.service.IncidentQueryService;
import com.pulse.simulator.SimulationService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import com.pulse.service.IncidentQueryService;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IncidentController.class)
class IncidentControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private SimulationService simulationService;

        @MockitoBean
        private IncidentQueryService incidentQueryService;

        @Test
        void shouldReturn20EventsWhenSimulateEndpointIsCalled() throws Exception {

                // Arrange
                SimulationService realService = new SimulationService();

                when(simulationService.generateSimulation())
                                .thenReturn(realService.generateSimulation());

                // Act and Assert
                mockMvc.perform(get("/api/incidents/simulate"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentTypeCompatibleWith(
                                                org.springframework.http.MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.length()").value(20));
        }
}
