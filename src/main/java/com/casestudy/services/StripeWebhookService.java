package com.casestudy.services;

public interface StripeWebhookService {
    void handleWebhook(String payload, String sigHeader);
}
