package se.lexicon.subscriptionapi.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.subscriptionapi.domain.constant.SubscriptionStatus;
import se.lexicon.subscriptionapi.domain.entity.Customer;
import se.lexicon.subscriptionapi.domain.entity.Plan;
import se.lexicon.subscriptionapi.domain.entity.Subscription;
import se.lexicon.subscriptionapi.dto.request.SubscriptionRequest;
import se.lexicon.subscriptionapi.dto.response.SubscriptionResponse;
import se.lexicon.subscriptionapi.mapper.SubscriptionMapper;
import se.lexicon.subscriptionapi.repository.CustomerRepository;
import se.lexicon.subscriptionapi.repository.PlanRepository;
import se.lexicon.subscriptionapi.repository.SubscriptionRepository;
import se.lexicon.subscriptionapi.service.SubscriptionService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final CustomerRepository customerRepository;
    private final PlanRepository planRepository;
    private final SubscriptionMapper subscriptionMapper;

    @Override
    public SubscriptionResponse create(SubscriptionRequest request) {

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found with id: " + request.customerId()
                ));

        Plan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Plan not found with id: " + request.planId()
                ));

        if (!plan.isActive()) {
            throw new IllegalStateException(
                    "Cannot subscribe to an inactive plan"
            );
        }

        boolean alreadySubscribed =
                subscriptionRepository.existsByCustomerIdAndStatusAndPlanServiceType(
                        customer.getId(),
                        SubscriptionStatus.ACTIVE,
                        plan.getServiceType()
                );

        if (alreadySubscribed) {
            throw new IllegalStateException(
                    "Customer already has an active subscription for service type: "
                            + plan.getServiceType()
            );
        }

        Subscription subscription = new Subscription();
        subscription.setCustomer(customer);
        subscription.setPlan(plan);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setStartDate(LocalDateTime.now());

        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        return subscriptionMapper.toResponse(savedSubscription);
    }

    @Override
    @Transactional(readOnly = true)
    public SubscriptionResponse findById(Long id) {
        return subscriptionRepository.findById(id)
                .map(subscriptionMapper::toResponse)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Subscription not found with id: " + id
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> findAll() {
        return subscriptionRepository.findAll()
                .stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> findByCustomerId(Long customerId) {
        return subscriptionRepository.findByCustomerId(customerId)
                .stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> findActiveByCustomerId(Long customerId) {
        return subscriptionRepository
                .findByCustomerIdAndStatus(
                        customerId,
                        SubscriptionStatus.ACTIVE
                )
                .stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @Override
    public SubscriptionResponse cancel(Long id) {

        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Subscription not found with id: " + id
                ));

        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Subscription is already cancelled"
            );
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setEndDate(LocalDateTime.now());

        Subscription updatedSubscription =
                subscriptionRepository.save(subscription);

        return subscriptionMapper.toResponse(updatedSubscription);
    }
}