package com.example.kafkademo;

import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ads")
public class AdController {

    private static final Pattern SLOT_PATTERN = Pattern.compile("[a-zA-Z0-9_-]{1,64}");

    private final AdServer adServer;

    public AdController(AdServer adServer) {
        this.adServer = adServer;
    }

    @GetMapping
    public ResponseEntity<AdCreative> serve(@RequestParam(defaultValue = "main") String slot) {
        if (!SLOT_PATTERN.matcher(slot).matches()) {
            return ResponseEntity.badRequest().build();
        }
        AdCreative creative = adServer.serve(slot);
        return creative == null ? ResponseEntity.noContent().build() : ResponseEntity.ok(creative);
    }

    @PostMapping("/{adId}/impressions")
    public ResponseEntity<Void> recordImpression(@PathVariable String adId) {
        return recordEvent(adServer.recordImpression(adId));
    }

    @PostMapping("/{adId}/clicks")
    public ResponseEntity<Void> recordClick(@PathVariable String adId) {
        return recordEvent(adServer.recordClick(adId));
    }

    @GetMapping("/{adId}/stats")
    public ResponseEntity<AdStats> stats(@PathVariable String adId) {
        Optional<AdStats> stats = adServer.getStats(adId);
        return stats.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Void> adServiceFailure(ResponseStatusException exception) {
        if (exception.getStatusCode() == HttpStatus.BAD_GATEWAY) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();
        }
        throw exception;
    }

    private ResponseEntity<Void> recordEvent(boolean recorded) {
        return recorded ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
