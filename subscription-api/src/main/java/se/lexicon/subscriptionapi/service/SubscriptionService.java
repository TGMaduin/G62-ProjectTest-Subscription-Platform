package se.lexicon.subscriptionapi.service;

import se.lexicon.subscriptionapi.dto.request.SubscriptionRequest;
import se.lexicon.subscriptionapi.dto.response.SubscriptionResponse;

import java.util.List;

public interface SubscriptionService {

    SubscriptionResponse create(SubscriptionRequest request);

    SubscriptionResponse findById(Long id);

    List<SubscriptionResponse> findAll();

    List<SubscriptionResponse> findByCustomerId(Long customerId);

    List<SubscriptionResponse> findActiveByCustomerId(Long customerId);

    SubscriptionResponse cancel(Long id);
}