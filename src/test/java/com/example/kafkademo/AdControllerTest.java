package com.example.kafkademo;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdController.class)
class AdControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdServer adServer;

    @Test
    void servesCreativeForRequestedSlot() throws Exception {
        when(adServer.serve("main")).thenReturn(new AdCreative(
                "demo-document-tools",
                "Local demo advertiser",
                "Keep your documents organized",
                "Sample creative",
                "Learn more",
                "https://example.com/",
                "main",
                true));

        mockMvc.perform(get("/api/ads").param("slot", "main"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.adId").value("demo-document-tools"))
                .andExpect(jsonPath("$.simulated").value(true))
                .andExpect(jsonPath("$.slot").value("main"));
    }

    @Test
    void rejectsInvalidSlot() throws Exception {
        mockMvc.perform(get("/api/ads").param("slot", "main/unsafe"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void recordsImpressionAndClickEvents() throws Exception {
        when(adServer.recordImpression("demo-document-tools")).thenReturn(true);
        when(adServer.recordClick("demo-document-tools")).thenReturn(true);

        mockMvc.perform(post("/api/ads/demo-document-tools/impressions"))
                .andExpect(status().isNoContent());
        mockMvc.perform(post("/api/ads/demo-document-tools/clicks"))
                .andExpect(status().isNoContent());

        verify(adServer).recordImpression("demo-document-tools");
        verify(adServer).recordClick("demo-document-tools");
    }

    @Test
    void returnsStatsForKnownCreative() throws Exception {
        when(adServer.getStats("demo-document-tools"))
                .thenReturn(Optional.of(new AdStats("demo-document-tools", 3, 1)));

        mockMvc.perform(get("/api/ads/demo-document-tools/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.impressions").value(3))
                .andExpect(jsonPath("$.clicks").value(1));
    }
}
