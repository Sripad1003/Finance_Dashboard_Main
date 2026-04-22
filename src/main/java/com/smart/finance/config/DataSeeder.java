package com.smart.finance.config;

import com.smart.finance.model.FinancialRecord;
import com.smart.finance.model.Role;
import com.smart.finance.model.TransactionType;
import com.smart.finance.model.User;
import com.smart.finance.repository.FinancialRecordRepository;
import com.smart.finance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Seeds the database with sample data on application startup.
 *
 * Interview points:
 * - CommandLineRunner runs AFTER the Spring context is fully initialized
 * - Better than data.sql because BCrypt encoding happens via the real PasswordEncoder bean
 * - We check if data already exists to avoid duplicate inserts on restart
 * - @Slf4j (Lombok) auto-creates a logger: private static final Logger log = ...
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final FinancialRecordRepository recordRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded, skipping...");
            return;
        }

        log.info("Seeding database with sample data...");

        // Create users with properly encoded passwords
        User admin = createUser("admin", "admin123", "admin@smart.com", "Admin User", Role.ADMIN);
        User analyst = createUser("analyst", "admin123", "analyst@smart.com", "Analyst User", Role.ANALYST);
        User viewer = createUser("viewer", "admin123", "viewer@smart.com", "Viewer User", Role.VIEWER);

        // Seed financial records
        // Income
        createRecord(new BigDecimal("5000.00"), TransactionType.INCOME, "Salary", LocalDate.of(2024, 1, 15), "January salary", admin);
        createRecord(new BigDecimal("5000.00"), TransactionType.INCOME, "Salary", LocalDate.of(2024, 2, 15), "February salary", admin);
        createRecord(new BigDecimal("5000.00"), TransactionType.INCOME, "Salary", LocalDate.of(2024, 3, 15), "March salary", admin);
        createRecord(new BigDecimal("1200.00"), TransactionType.INCOME, "Freelance", LocalDate.of(2024, 1, 20), "Website project", admin);
        createRecord(new BigDecimal("800.00"), TransactionType.INCOME, "Freelance", LocalDate.of(2024, 2, 25), "Logo design", admin);
        createRecord(new BigDecimal("500.00"), TransactionType.INCOME, "Investment", LocalDate.of(2024, 3, 1), "Dividend payment", admin);

        // Expenses
        createRecord(new BigDecimal("1500.00"), TransactionType.EXPENSE, "Rent", LocalDate.of(2024, 1, 1), "January rent", admin);
        createRecord(new BigDecimal("1500.00"), TransactionType.EXPENSE, "Rent", LocalDate.of(2024, 2, 1), "February rent", admin);
        createRecord(new BigDecimal("1500.00"), TransactionType.EXPENSE, "Rent", LocalDate.of(2024, 3, 1), "March rent", admin);
        createRecord(new BigDecimal("300.00"), TransactionType.EXPENSE, "Utilities", LocalDate.of(2024, 1, 10), "Electricity + water", admin);
        createRecord(new BigDecimal("280.00"), TransactionType.EXPENSE, "Utilities", LocalDate.of(2024, 2, 10), "Electricity + water", admin);
        createRecord(new BigDecimal("350.00"), TransactionType.EXPENSE, "Utilities", LocalDate.of(2024, 3, 10), "Electricity + water", admin);
        createRecord(new BigDecimal("450.00"), TransactionType.EXPENSE, "Food", LocalDate.of(2024, 1, 31), "Groceries January", admin);
        createRecord(new BigDecimal("500.00"), TransactionType.EXPENSE, "Food", LocalDate.of(2024, 2, 28), "Groceries February", admin);
        createRecord(new BigDecimal("400.00"), TransactionType.EXPENSE, "Food", LocalDate.of(2024, 3, 31), "Groceries March", admin);
        createRecord(new BigDecimal("150.00"), TransactionType.EXPENSE, "Transport", LocalDate.of(2024, 1, 15), "Monthly bus pass", admin);
        createRecord(new BigDecimal("150.00"), TransactionType.EXPENSE, "Transport", LocalDate.of(2024, 2, 15), "Monthly bus pass", admin);
        createRecord(new BigDecimal("200.00"), TransactionType.EXPENSE, "Entertainment", LocalDate.of(2024, 3, 20), "Concert tickets", admin);

        log.info("Database seeded successfully! Users: admin/admin123, analyst/admin123, viewer/admin123");
    }

    private User createUser(String username, String password, String email, String fullName, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setFullName(fullName);
        user.setRole(role);
        user.setActive(true);
        return userRepository.save(user);
    }

    private void createRecord(BigDecimal amount, TransactionType type, String category,
                               LocalDate date, String description, User createdBy) {
        FinancialRecord record = new FinancialRecord();
        record.setAmount(amount);
        record.setType(type);
        record.setCategory(category);
        record.setDate(date);
        record.setDescription(description);
        record.setCreatedBy(createdBy);
        recordRepository.save(record);
    }
}
