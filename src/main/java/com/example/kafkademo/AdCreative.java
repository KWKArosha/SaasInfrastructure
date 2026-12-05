package com.example.kafkademo;

public record AdCreative(
        String adId,
        String advertiser,
        String headline,
        String description,
        String callToAction,
        String clickUrl,
        String slot,
        boolean simulated) {
}
