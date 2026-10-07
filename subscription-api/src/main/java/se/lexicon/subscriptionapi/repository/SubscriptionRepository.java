package se.lexicon.subscriptionapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.lexicon.subscriptionapi.domain.constant.ServiceType;
import se.lexicon.subscriptionapi.domain.constant.SubscriptionStatus;
import se.lexicon.subscriptionapi.domain.entity.Subscription;

import java.util.List;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByCustomerId(Long customerId);

    List<Subscription> findByCustomerIdAndStatus(
            Long customerId,
            SubscriptionStatus status
    );

    boolean existsByCustomerIdAndStatusAndPlanServiceType(
            Long customerId,
            SubscriptionStatus status,
            ServiceType serviceType
    );

    boolean existsByPlanId(Long planId);
}