package com.baseltrack.controller;

import com.baseltrack.dto.response.DataFeedResponse;
import com.baseltrack.dto.response.SourceSystemResponse;
import com.baseltrack.dto.response.IngestionScheduleResponse;
import com.baseltrack.security.GatewayPrincipal;
import com.baseltrack.service.IngestionService;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class IngestionPathVariableBindingTest {
    @Test
    void sourceSystemIdPathVariableBindsToServiceArgument() throws Exception {
        IngestionService service = mock(IngestionService.class);
        when(service.getSource(eq(42L), anyList()))
                .thenReturn(new SourceSystemResponse(42L, "TEST", "Test source", null, null, "ACTIVE", null));
        MockMvc mvc = mockMvc(new SourceSystemController(service));

        mvc.perform(get("/api/source-systems/42"))
                .andExpect(status().isOk());

        verify(service).getSource(eq(42L), anyList());
    }

    @Test
    void feedIdPathVariableBindsToServiceArgument() throws Exception {
        IngestionService service = mock(IngestionService.class);
        when(service.getFeed(eq(42L), anyList()))
                .thenReturn(new DataFeedResponse(42L, "TEST", "Test feed", 7L, null, "CSV", "ACTIVE"));
        MockMvc mvc = mockMvc(new DataFeedController(service));

        mvc.perform(get("/api/data-feeds/42"))
                .andExpect(status().isOk());

        verify(service).getFeed(eq(42L), anyList());
    }

    @Test
    void scheduleIdPathVariableBindsToServiceArgument() throws Exception {
        IngestionService service = mock(IngestionService.class);
        when(service.getSchedule(eq(42L), anyList()))
                .thenReturn(mock(IngestionScheduleResponse.class));
        MockMvc mvc = mockMvc(new IngestionScheduleController(service));

        mvc.perform(get("/api/ingestion-schedules/42"))
                .andExpect(status().isOk());

        verify(service).getSchedule(eq(42L), anyList());
    }

    private MockMvc mockMvc(Object controller) {
        HandlerMethodArgumentResolver principalResolver = new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return parameter.getParameterType() == GatewayPrincipal.class;
            }

            @Override
            public Object resolveArgument(
                    MethodParameter parameter,
                    ModelAndViewContainer mavContainer,
                    NativeWebRequest webRequest,
                    WebDataBinderFactory binderFactory) {
                return new GatewayPrincipal("1", "test-user", List.of(), List.of(), List.of("7"), "test-session");
            }
        };
        StandaloneMockMvcBuilder builder = standaloneSetup(controller);
        builder.setCustomArgumentResolvers(principalResolver);
        return builder.build();
    }
}
