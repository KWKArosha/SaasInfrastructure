# Simulated Ad Service

This folder is an independent Spring Boot project that simulates the ad-serving side of an advertising network. It requires no publisher account, external network, or API key. Its sample campaigns and in-memory event counters are for local integration and demonstration only; they do not produce revenue.

## Run independently

From this directory:

```bash
mvn spring-boot:run
```

The service listens on port `8090` by default. Override it with `SERVER_PORT`.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| `GET` | `/v1/ads?slot=main` | Serve the next sample campaign for a placement |
| `POST` | `/v1/ads/{adId}/impressions` | Record an impression for a served creative |
| `POST` | `/v1/ads/{adId}/clicks` | Record a click for a served creative |
| `GET` | `/v1/ads/{adId}/stats` | Read in-memory impression and click counts |
| `GET` | `/v1/health` | Basic service health check |

Example:

```bash
curl 'http://localhost:8090/v1/ads?slot=main'
curl -X POST http://localhost:8090/v1/ads/demo-document-tools/impressions
curl http://localhost:8090/v1/ads/demo-document-tools/stats
```

Stats are held in memory and reset when this process restarts. A click/impression is accepted only after that campaign has been served by this process.

## Integration topology

The browser requests ads from the main application API. The main API calls this service server-to-server using `AD_SERVER_BASE_URL`; it does not expose this service's internal URL or any provider credentials to the browser. The default local URL is `http://localhost:8090`. Docker Compose points the API to `http://ad-server:8090`.

This project intentionally owns its campaign catalog, ad-serving routes, event recording, and statistics. It can later be replaced with a real provider adapter without making the browser call a vendor directly.
