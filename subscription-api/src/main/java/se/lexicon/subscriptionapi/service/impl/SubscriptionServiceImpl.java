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
import se.lexicon.subscriptionapi.exception.BusinessRuleException;
import se.lexicon.subscriptionapi.exception.ForbiddenOperationException;
import se.lexicon.subscriptionapi.exception.ResourceNotFoundException;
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
    public SubscriptionResponse create(
            String customerEmail,
            SubscriptionRequest request) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with email: " + customerEmail
                ));

        Plan plan = planRepository.findById(request.planId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Plan not found with id: " + request.planId()
                ));

        if (!plan.isActive()) {
            throw new BusinessRuleException(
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
            throw new BusinessRuleException(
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
                .orElseThrow(() -> new ResourceNotFoundException(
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
    public List<SubscriptionResponse> findByCustomerEmail(String customerEmail) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with email: " + customerEmail
                ));

        return subscriptionRepository.findByCustomerId(customer.getId())
                .stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> findActiveByCustomerEmail(String customerEmail) {

        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with email: " + customerEmail
                ));

        return subscriptionRepository.findByCustomerIdAndStatus(
                        customer.getId(),
                        SubscriptionStatus.ACTIVE
                )
                .stream()
                .map(subscriptionMapper::toResponse)
                .toList();
    }

    @Override
    public SubscriptionResponse cancel(Long id, String customerEmail) {

        Subscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subscription not found with id: " + id
                ));

        if (!subscription.getCustomer().getEmail().equals(customerEmail)) {
            throw new ForbiddenOperationException(
                    "Subscription does not belong to authenticated customer"
            );
        }

        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new BusinessRuleException(
                    "Subscription is already cancelled"
            );
        }

        subscription.setStatus(SubscriptionStatus.CANCELLED);
        subscription.setEndDate(LocalDateTime.now());

        Subscription updatedSubscription =
                subscriptionRepository.save(subscription);

        return subscriptionMapper.toResponse(updatedSubscription);
    }

    @Override
    public SubscriptionResponse changePlan(
            Long subscriptionId,
            Long newPlanId,
            String customerEmail) {

        Subscription subscription = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subscription not found with id: " + subscriptionId
                ));

        if (!subscription.getCustomer().getEmail().equals(customerEmail)) {
            throw new ForbiddenOperationException(
                    "Subscription does not belong to authenticated customer"
            );
        }

        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new BusinessRuleException(
                    "Cannot change plan for a cancelled subscription"
            );
        }

        Plan newPlan = planRepository.findById(newPlanId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Plan not found with id: " + newPlanId
                ));

        if (!newPlan.isActive()) {
            throw new BusinessRuleException(
                    "Cannot change to an inactive plan"
            );
        }

        Plan currentPlan = subscription.getPlan();

        if (currentPlan.getServiceType() != newPlan.getServiceType()) {
            throw new BusinessRuleException(
                    "New plan must have the same service type"
            );
        }

        if (!currentPlan.getOperator().getId()
                .equals(newPlan.getOperator().getId())) {
            throw new BusinessRuleException(
                    "New plan must belong to the same operator"
            );
        }

        subscription.setPlan(newPlan);

        Subscription updatedSubscription =
                subscriptionRepository.save(subscription);

        return subscriptionMapper.toResponse(updatedSubscription);
    }
}