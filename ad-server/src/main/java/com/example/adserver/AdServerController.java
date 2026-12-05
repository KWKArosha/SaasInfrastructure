package com.example.adserver;

import java.util.regex.Pattern;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
public class AdServerController {

    private static final Pattern SLOT_PATTERN = Pattern.compile("[a-zA-Z0-9_-]{1,64}");

    private final CampaignService campaignService;

    public AdServerController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping("/ads")
    public ResponseEntity<AdCreative> serve(@RequestParam(defaultValue = "main") String slot) {
        if (!SLOT_PATTERN.matcher(slot).matches()) {
            return ResponseEntity.badRequest().build();
        }
        return campaignService.serve(slot)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/ads/{adId}/impressions")
    public ResponseEntity<Void> impression(@PathVariable String adId) {
        return recordEvent(campaignService.recordImpression(adId));
    }

    @PostMapping("/ads/{adId}/clicks")
    public ResponseEntity<Void> click(@PathVariable String adId) {
        return recordEvent(campaignService.recordClick(adId));
    }

    @GetMapping("/ads/{adId}/stats")
    public ResponseEntity<AdStats> stats(@PathVariable String adId) {
        return campaignService.getStats(adId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/health")
    public ResponseEntity<Void> health() {
        return ResponseEntity.ok().build();
    }

    private ResponseEntity<Void> recordEvent(boolean recorded) {
        return recorded ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
