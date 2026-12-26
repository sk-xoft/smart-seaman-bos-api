package com.seaman.controller;

import com.seaman.constant.AppStatus;
import com.seaman.model.response.DeliveryTrackingRunResponse;
import com.seaman.service.DocumentDeliveryTrackingService;
import com.seaman.service.DocumentRenewalDetailService;
import com.seaman.service.MessageCodeService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DocumentRenewalControllerTest {

    private final DocumentDeliveryTrackingService trackingService = mock(DocumentDeliveryTrackingService.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new DocumentRenewalController(
            mock(DocumentRenewalDetailService.class), trackingService, mock(MessageCodeService.class))).build();

    @Test
    void runsTrackingWithoutRequestBody() throws Exception {
        when(trackingService.tryRun()).thenReturn(Optional.of(new DeliveryTrackingRunResponse(5, 2, 1)));

        mvc.perform(post("/v1/document-renewals/tracking/run"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(AppStatus.SUCCESS_CODE))
                .andExpect(jsonPath("$.data.checked").value(5))
                .andExpect(jsonPath("$.data.delivered").value(2))
                .andExpect(jsonPath("$.data.failed").value(1));
    }

    @Test
    void returnsConflictWhenTrackingIsRunning() throws Exception {
        when(trackingService.tryRun()).thenReturn(Optional.empty());

        mvc.perform(post("/v1/document-renewals/tracking/run"))
                .andExpect(status().isConflict());
    }
}
