package com.example.adserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CampaignServiceTest {

    @Test
    void servesRotatingCampaignsWithRequestedSlot() {
        CampaignService campaignService = new CampaignService();

        AdCreative first = campaignService.serve("main").orElseThrow();
        AdCreative second = campaignService.serve("main").orElseThrow();

        assertEquals("main", first.slot());
        assertEquals("main", second.slot());
        assertFalse(first.adId().equals(second.adId()));
        assertTrue(first.simulated());
    }

    @Test
    void tracksEventsForServedCampaignAndRejectsUnknownCampaign() {
        CampaignService campaignService = new CampaignService();
        AdCreative creative = campaignService.serve("main").orElseThrow();

        assertTrue(campaignService.recordImpression(creative.adId()));
        assertTrue(campaignService.recordClick(creative.adId()));
        assertFalse(campaignService.recordClick("unknown-ad"));

        AdStats stats = campaignService.getStats(creative.adId()).orElseThrow();
        assertEquals(1, stats.impressions());
        assertEquals(1, stats.clicks());
        assertTrue(campaignService.getStats("unknown-ad").isEmpty());
    }
}
