package se.lexicon.subscriptionapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import se.lexicon.subscriptionapi.domain.constant.Role;
import se.lexicon.subscriptionapi.domain.constant.ServiceType;
import se.lexicon.subscriptionapi.domain.entity.Customer;
import se.lexicon.subscriptionapi.domain.entity.Operator;
import se.lexicon.subscriptionapi.domain.entity.Plan;
import se.lexicon.subscriptionapi.repository.CustomerRepository;
import se.lexicon.subscriptionapi.repository.OperatorRepository;
import se.lexicon.subscriptionapi.repository.PlanRepository;

import java.math.BigDecimal;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final OperatorRepository operatorRepository;
    private final PlanRepository planRepository;

    @Override
    public void run(String... args) throws Exception {
        seedAdminUser();
        seedRegularUser();
        seedOperators();
        seedPlans();
    }

    private void seedAdminUser() {
        String adminEmail = "admin@example.com";
        if (!customerRepository.existsByEmail(adminEmail)) {
            Customer admin = new Customer();
            admin.setEmail(adminEmail);
            admin.setFirstName("Admin");
            admin.setLastName("Adminson");
            admin.setPassword(passwordEncoder.encode("password"));
            admin.setRoles(Set.of(Role.ROLE_ADMIN, Role.ROLE_USER));
            customerRepository.save(admin);
            System.out.println("[DATA_SEED] Admin user created: " + adminEmail);
        }
    }

    private void seedRegularUser() {
        String userEmail = "user@example.com";
        if (!customerRepository.existsByEmail(userEmail)) {
            Customer user = new Customer();
            user.setEmail(userEmail);
            user.setFirstName("User");
            user.setLastName("Userson");
            user.setPassword(passwordEncoder.encode("password"));
            user.setRoles(Set.of(Role.ROLE_USER));
            customerRepository.save(user);
            System.out.println("[DATA_SEED] Regular user created: " + userEmail);
        }
    }

    private void seedOperators() {
        seedOperator("Nordic Telecom");
        seedOperator("Scandinavian Mobile");
    }

    private void seedOperator(String name) {
        if (!operatorRepository.existsByName(name)) {
            Operator operator = new Operator();
            operator.setName(name);
            operatorRepository.save(operator);

            System.out.println("[DATA_SEED] Operator created: " + name);
        }
    }

    private void seedPlans() {
        Operator nordicTelecom = operatorRepository.findByName("Nordic Telecom")
                .orElseThrow();

        Operator scandinavianMobile = operatorRepository.findByName("Scandinavian Mobile")
                .orElseThrow();

        seedPlan(
                "Nordic Fiber 100",
                ServiceType.INTERNET,
                new BigDecimal("299.00"),
                null,
                true,
                nordicTelecom
        );

        seedPlan(
                "Nordic Fiber 500",
                ServiceType.INTERNET,
                new BigDecimal("449.00"),
                null,
                true,
                nordicTelecom
        );

        seedPlan(
                "Nordic Mobile 20",
                ServiceType.MOBILE,
                new BigDecimal("199.00"),
                20,
                true,
                nordicTelecom
        );

        seedPlan(
                "Scandinavian Mobile 10",
                ServiceType.MOBILE,
                new BigDecimal("149.00"),
                10,
                true,
                scandinavianMobile
        );

        seedPlan(
                "Scandinavian Mobile 50",
                ServiceType.MOBILE,
                new BigDecimal("249.00"),
                50,
                true,
                scandinavianMobile
        );

        seedPlan(
                "Scandinavian Legacy",
                ServiceType.MOBILE,
                new BigDecimal("99.00"),
                5,
                false,
                scandinavianMobile
        );
    }

    private void seedPlan(
            String name,
            ServiceType serviceType,
            BigDecimal price,
            Integer dataLimit,
            boolean active,
            Operator operator) {

        if (!planRepository.existsByName(name)) {
            Plan plan = new Plan();

            plan.setName(name);
            plan.setServiceType(serviceType);
            plan.setPrice(price);
            plan.setDataLimit(dataLimit);
            plan.setActive(active);
            plan.setOperator(operator);

            planRepository.save(plan);

            System.out.println("[DATA_SEED] Plan created: " + name);
        }
    }

}
