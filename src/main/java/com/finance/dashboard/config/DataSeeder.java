package com.finance.dashboard.config;

import com.finance.dashboard.entity.Transaction;
import com.finance.dashboard.entity.User;
import com.finance.dashboard.enums.Role;
import com.finance.dashboard.enums.TransactionType;
import com.finance.dashboard.repository.TransactionRepository;
import com.finance.dashboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds the database with demo data on every startup.
 * This makes it really easy to test the API immediately without manual setup.
 *
 * Demo accounts:
 *   admin   / admin123   (ADMIN role)
 *   analyst / analyst123 (ANALYST role)
 *   viewer  / viewer123  (VIEWER role)
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedTransactions();
        log.info("=== Demo data seeded successfully ===");
        log.info("Login as admin   -> username: admin,   password: admin123");
        log.info("Login as analyst -> username: analyst, password: analyst123");
        log.info("Login as viewer  -> username: viewer,  password: viewer123");
    }

    private void seedUsers() {
        if (userRepository.count() > 0) return;

        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@finance.com")
                .role(Role.ADMIN)
                .active(true)
                .build();

        User analyst = User.builder()
                .username("analyst")
                .password(passwordEncoder.encode("analyst123"))
                .email("analyst@finance.com")
                .role(Role.ANALYST)
                .active(true)
                .build();

        User viewer = User.builder()
                .username("viewer")
                .password(passwordEncoder.encode("viewer123"))
                .email("viewer@finance.com")
                .role(Role.VIEWER)
                .active(true)
                .build();

        userRepository.save(admin);
        userRepository.save(analyst);
        userRepository.save(viewer);
    }

    private void seedTransactions() {
        if (transactionRepository.count() > 0) return;

        User admin = userRepository.findByUsername("admin").orElseThrow();

        // Income entries
        saveTransaction(admin, new BigDecimal("85000.00"), TransactionType.INCOME,  "Salary",     LocalDate.now().minusDays(2),  "March salary");
        saveTransaction(admin, new BigDecimal("15000.00"), TransactionType.INCOME,  "Freelance",  LocalDate.now().minusDays(10), "Website project");
        saveTransaction(admin, new BigDecimal("5000.00"),  TransactionType.INCOME,  "Investments",LocalDate.now().minusDays(15), "Dividend payout");
        saveTransaction(admin, new BigDecimal("80000.00"), TransactionType.INCOME,  "Salary",     LocalDate.now().minusMonths(1),"February salary");
        saveTransaction(admin, new BigDecimal("8000.00"),  TransactionType.INCOME,  "Freelance",  LocalDate.now().minusMonths(1).minusDays(5), "Logo design");

        // Expense entries
        saveTransaction(admin, new BigDecimal("18000.00"), TransactionType.EXPENSE, "Rent",       LocalDate.now().minusDays(1),  "Monthly rent");
        saveTransaction(admin, new BigDecimal("4500.00"),  TransactionType.EXPENSE, "Food",       LocalDate.now().minusDays(3),  "Groceries + dining");
        saveTransaction(admin, new BigDecimal("2200.00"),  TransactionType.EXPENSE, "Transport",  LocalDate.now().minusDays(5),  "Fuel and cab");
        saveTransaction(admin, new BigDecimal("999.00"),   TransactionType.EXPENSE, "Utilities",  LocalDate.now().minusDays(7),  "Electricity bill");
        saveTransaction(admin, new BigDecimal("1500.00"),  TransactionType.EXPENSE, "Subscriptions", LocalDate.now().minusDays(8), "Netflix, Spotify, etc.");
        saveTransaction(admin, new BigDecimal("3000.00"),  TransactionType.EXPENSE, "Shopping",   LocalDate.now().minusDays(12), "Clothes");
        saveTransaction(admin, new BigDecimal("18000.00"), TransactionType.EXPENSE, "Rent",       LocalDate.now().minusMonths(1), "February rent");
        saveTransaction(admin, new BigDecimal("5200.00"),  TransactionType.EXPENSE, "Food",       LocalDate.now().minusMonths(1).minusDays(4), "Restaurants");
    }

    private void saveTransaction(User user, BigDecimal amount, TransactionType type,
                                  String category, LocalDate date, String notes) {
        transactionRepository.save(Transaction.builder()
                .amount(amount)
                .type(type)
                .category(category)
                .date(date)
                .notes(notes)
                .createdBy(user)
                .build());
    }
}
