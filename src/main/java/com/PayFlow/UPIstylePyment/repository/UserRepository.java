package com.PayFlow.UPIstylePyment.repository;

import com.PayFlow.UPIstylePyment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for User.
 *
 * Demonstrates three approaches to custom queries:
 * 1. Derived query methods (findByUpiId)
 * 2. @Query with JPQL (findUsersWithBalanceAbove)
 * 3. Native SQL (not used here — see README for why)
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // ──────────────────────────────────────────────────────────────────────
    // Approach 1: Derived Query Method
    // ──────────────────────────────────────────────────────────────────────
    // Spring Data parses the method name and generates SQL automatically.
    // No annotation needed. Works for simple queries.

    /**
     * Find a user by their UPI ID.
     * SQL generated: SELECT * FROM users WHERE upi_id = ?
     */
    Optional<User> findByUpiId(String upiId);

    /**
     * Check if a UPI ID already exists (for uniqueness validation).
     */
    boolean existsByUpiId(String upiId);

    /**
     * Check if a phone number already exists (for uniqueness validation).
     */
    boolean existsByPhoneNumber(String phoneNumber);

    // ──────────────────────────────────────────────────────────────────────
    // Approach 2: @Query with JPQL
    // ──────────────────────────────────────────────────────────────────────
    // JPQL (Java Persistence Query Language) queries the entity model,
    // not the database tables directly. Uses Java class/field names.
    // Database-agnostic — works with any SQL database.

    /**
     * Find all users whose balance is greater than or equal to the given amount.
     *
     * JPQL uses entity names (User) and field names (balance), not table/column names.
     * Spring translates this to SQL based on the @Entity mapping.
     *
     * @param minBalance minimum balance threshold
     * @return list of users with balance >= minBalance
     */
    @Query("SELECT u FROM User u WHERE u.balance >= :minBalance")
    List<User> findUsersWithBalanceAbove(@Param("minBalance") Double minBalance);

    /**
     * Count how many users have a balance above a threshold.
     * Demonstrates JPQL aggregate functions.
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.balance >= :threshold")
    Long countUsersWithBalanceAbove(@Param("threshold") Double threshold);
}
