package com.PayFlow.UPIstylePyment.entity;

import jakarta.persistence.*;

/**
 * Represents a registered PayFlow user with a wallet balance.
 *
 * JPA naming convention demonstration:
 *   Java field (camelCase)  →  DB column (snake_case)
 *   ─────────────────────────────────────────────────
 *   upiId                  →  upi_id
 *   phoneNumber            →  phone_number
 *
 * The name attribute in @Column makes this mapping EXPLICIT.
 * Even without it, JPA would produce the same column names automatically,
 * but explicit names are self-documenting and immune to naming strategy changes.
 */
@Entity
@Table(name = "users")          // → creates table named "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // auto-increment PK (1, 2, 3 ...)
    private Long id;

    @Column(nullable = false)
    private String name;

    /**
     * upi_id column.
     * unique = true  → H2 generates a UNIQUE constraint on this column.
     * nullable = false → NOT NULL constraint.
     */
    @Column(name = "upi_id", nullable = false, unique = true)
    private String upiId;

    /**
     * phone_number column.
     */
    @Column(name = "phone_number", nullable = false, unique = true)
    private String phoneNumber;

    @Column(nullable = false)
    private Double balance;

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    /** Required by JPA — Hibernate uses this to reconstruct objects from DB rows. */
    public User() {}

    public User(Long id, String name, String upiId, String phoneNumber, Double balance) {
        this.id = id;
        this.name = name;
        this.upiId = upiId;
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    // ----------------------------------------------------------------
    // Getters & Setters
    // ----------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    // ----------------------------------------------------------------
    // toString — useful for Hibernate logs and debugging
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", upiId='" + upiId + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", balance=" + balance +
                '}';
    }
}
