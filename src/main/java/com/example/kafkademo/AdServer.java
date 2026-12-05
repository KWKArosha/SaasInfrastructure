package com.example.kafkademo;

import java.util.Optional;

public interface AdServer {

    AdCreative serve(String slot);

    boolean recordImpression(String adId);

    boolean recordClick(String adId);

    Optional<AdStats> getStats(String adId);
}
