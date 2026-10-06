package se.lexicon.subscriptionapi.service;

import se.lexicon.subscriptionapi.dto.request.SubscriptionRequest;
import se.lexicon.subscriptionapi.dto.response.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponse create(String customerEmail, SubscriptionRequest request);

    SubscriptionResponse findById(Long id);

    List<SubscriptionResponse> findAll();

    List<SubscriptionResponse> findByCustomerEmail(String customerEmail);

    List<SubscriptionResponse> findActiveByCustomerEmail(String customerEmail);

    SubscriptionResponse cancel(Long id, String customerEmail);

    SubscriptionResponse changePlan(
            Long subscriptionId,
            Long newPlanId,
            String customerEmail
    );
}