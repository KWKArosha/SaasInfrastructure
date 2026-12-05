package com.example.kafkademo;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HttpAdServer implements AdServer {

    private final RestClient restClient;

    public HttpAdServer(
            RestClient.Builder restClientBuilder,
            @Value("${app.ads.base-url}") String adServerBaseUrl) {
        this.restClient = restClientBuilder.baseUrl(adServerBaseUrl).build();
    }

    @Override
    public AdCreative serve(String slot) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/v1/ads").queryParam("slot", slot).build())
                    .retrieve()
                    .body(AdCreative.class);
        } catch (RestClientException exception) {
            throw serviceUnavailable(exception);
        }
    }

    @Override
    public boolean recordImpression(String adId) {
        return postEvent(adId, "impressions");
    }

    @Override
    public boolean recordClick(String adId) {
        return postEvent(adId, "clicks");
    }

    @Override
    public Optional<AdStats> getStats(String adId) {
        try {
            AdStats stats = restClient.get()
                    .uri("/v1/ads/{adId}/stats", adId)
                    .retrieve()
                    .body(AdStats.class);
            return Optional.ofNullable(stats);
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }
            throw serviceUnavailable(exception);
        } catch (RestClientException exception) {
            throw serviceUnavailable(exception);
        }
    }

    private boolean postEvent(String adId, String eventType) {
        try {
            restClient.post()
                    .uri("/v1/ads/{adId}/{eventType}", adId, eventType)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                return false;
            }
            throw serviceUnavailable(exception);
        } catch (RestClientException exception) {
            throw serviceUnavailable(exception);
        }
    }

    private ResponseStatusException serviceUnavailable(RestClientException exception) {
        return new ResponseStatusException(
                HttpStatus.BAD_GATEWAY,
                "The configured ad service is unavailable.",
                exception);
    }
}
