package se.lexicon.subscriptionapi.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.lexicon.subscriptionapi.domain.constant.ServiceType;
import se.lexicon.subscriptionapi.domain.entity.Operator;
import se.lexicon.subscriptionapi.domain.entity.Plan;
import se.lexicon.subscriptionapi.dto.request.PlanRequest;
import se.lexicon.subscriptionapi.dto.response.PlanResponse;
import se.lexicon.subscriptionapi.exception.BusinessRuleException;
import se.lexicon.subscriptionapi.exception.ResourceNotFoundException;
import se.lexicon.subscriptionapi.mapper.PlanMapper;
import se.lexicon.subscriptionapi.repository.OperatorRepository;
import se.lexicon.subscriptionapi.repository.PlanRepository;
import se.lexicon.subscriptionapi.repository.SubscriptionRepository;
import se.lexicon.subscriptionapi.service.PlanService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;
    private final OperatorRepository operatorRepository;
    private final PlanMapper planMapper;
    private final SubscriptionRepository subscriptionRepository;

    @Override
    public PlanResponse create(PlanRequest request) {

        Operator operator = operatorRepository.findById(request.operatorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Operator not found with id: " + request.operatorId()
                ));

        Plan plan = new Plan();
        plan.setName(request.name());
        plan.setServiceType(request.serviceType());
        plan.setPrice(request.price());
        plan.setDataLimit(request.dataLimit());
        plan.setActive(request.active());
        plan.setOperator(operator);

        Plan savedPlan = planRepository.save(plan);

        return planMapper.toResponse(savedPlan);
    }

    @Override
    @Transactional(readOnly = true)
    public PlanResponse findById(Long id) {
        return planRepository.findById(id)
                .map(planMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Plan not found with id: " + id
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> findAll() {
        return planRepository.findAll()
                .stream()
                .map(planMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> findActive() {
        return planRepository.findByActiveTrue()
                .stream()
                .map(planMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> findActiveByServiceType(ServiceType serviceType) {
        return planRepository.findByActiveTrueAndServiceType(serviceType)
                .stream()
                .map(planMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlanResponse> findActiveByOperatorId(Long operatorId) {
        return planRepository.findByActiveTrueAndOperatorId(operatorId)
                .stream()
                .map(planMapper::toResponse)
                .toList();
    }

    @Override
    public PlanResponse update(Long id, PlanRequest request) {

        Plan plan = planRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Plan not found with id: " + id
                ));

        Operator operator = operatorRepository.findById(request.operatorId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Operator not found with id: " + request.operatorId()
                ));

        plan.setName(request.name());
        plan.setServiceType(request.serviceType());
        plan.setPrice(request.price());
        plan.setDataLimit(request.dataLimit());
        plan.setActive(request.active());
        plan.setOperator(operator);

        Plan updatedPlan = planRepository.save(plan);

        return planMapper.toResponse(updatedPlan);
    }

    @Override
    public void delete(Long id) {
        if (!planRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Plan not found with id: " + id
            );
        }

        if (subscriptionRepository.existsByPlanId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete plan with existing subscriptions"
            );
        }

        planRepository.deleteById(id);
    }
}