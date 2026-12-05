package com.example.adserver;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class CampaignService {

    private static final List<Campaign> CAMPAIGNS = List.of(
            new Campaign(
                    "demo-document-tools",
                    "Paperplane Workspace",
                    "Make more room for focused work",
                    "A sample campaign for tools that help keep everyday documents organized.",
                    "Explore workspace tools",
                    "https://example.com/workspace"),
            new Campaign(
                    "demo-cloud-storage",
                    "Northstar Cloud",
                    "Your files, ready when you are",
                    "A sample cloud storage campaign served by this independent demo ad service.",
                    "Discover cloud storage",
                    "https://example.com/cloud"));

    private final AtomicLong selectionSequence = new AtomicLong();
    private final Map<String, Counters> countersByAdId = new ConcurrentHashMap<>();

    public Optional<AdCreative> serve(String slot) {
        if (CAMPAIGNS.isEmpty()) {
            return Optional.empty();
        }
        Campaign campaign = CAMPAIGNS.get((int) Math.floorMod(
                selectionSequence.getAndIncrement(), CAMPAIGNS.size()));
        countersByAdId.computeIfAbsent(campaign.adId(), ignored -> new Counters());
        return Optional.of(new AdCreative(
                campaign.adId(),
                campaign.advertiser(),
                campaign.headline(),
                campaign.description(),
                campaign.callToAction(),
                campaign.clickUrl(),
                slot,
                true));
    }

    public boolean recordImpression(String adId) {
        Counters counters = countersByAdId.get(adId);
        if (counters == null) {
            return false;
        }
        counters.impressions().incrementAndGet();
        return true;
    }

    public boolean recordClick(String adId) {
        Counters counters = countersByAdId.get(adId);
        if (counters == null) {
            return false;
        }
        counters.clicks().incrementAndGet();
        return true;
    }

    public Optional<AdStats> getStats(String adId) {
        Counters counters = countersByAdId.get(adId);
        if (counters == null) {
            return Optional.empty();
        }
        return Optional.of(new AdStats(
                adId,
                counters.impressions().get(),
                counters.clicks().get()));
    }

    private record Campaign(
            String adId,
            String advertiser,
            String headline,
            String description,
            String callToAction,
            String clickUrl) {
    }

    private record Counters(AtomicLong impressions, AtomicLong clicks) {
        private Counters() {
            this(new AtomicLong(), new AtomicLong());
        }
    }
}
