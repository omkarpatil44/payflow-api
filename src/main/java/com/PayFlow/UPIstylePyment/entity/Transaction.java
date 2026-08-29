package com.PayFlow.UPIstylePyment.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Records a single money transfer between two PayFlow users.
 *
 * Design decision: No foreign-key relationships yet.
 * Sender and receiver are stored as plain UPI ID strings.
 * Relational mapping (@ManyToOne, @JoinColumn) is covered in a future session.
 *
 * JPA naming convention demonstration:
 *   Java field (camelCase)  →  DB column (snake_case)
 *   ─────────────────────────────────────────────────
 *   senderUpiId            →  sender_upi_id
 *   receiverUpiId          →  receiver_upi_id
 *   createdAt              →  created_at
 */
@Entity
@Table(name = "transactions")   // → creates table named "transactions"
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // auto-increment PK
    private Long id;

    /**
     * sender_upi_id column.
     * Stores the UPI ID of the user sending money (e.g. "alice@payflow").
     */
    @Column(name = "sender_upi_id", nullable = false)
    private String senderUpiId;

    /**
     * receiver_upi_id column.
     * Stores the UPI ID of the user receiving money (e.g. "bob@payflow").
     */
    @Column(name = "receiver_upi_id", nullable = false)
    private String receiverUpiId;

    @Column(nullable = false)
    private Double amount;

    /**
     * created_at column.
     * Set automatically by @PrePersist just before Hibernate inserts the row.
     * The application never needs to set this manually.
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * @PrePersist runs once, right before INSERT.
     * Guarantees createdAt is always populated — even if the caller forgets to set it.
     */
    @PrePersist
    private void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ----------------------------------------------------------------
    // Constructors
    // ----------------------------------------------------------------

    /** Required by JPA. */
    public Transaction() {}

    public Transaction(Long id, String senderUpiId, String receiverUpiId,
                       Double amount, LocalDateTime createdAt) {
        this.id = id;
        this.senderUpiId = senderUpiId;
        this.receiverUpiId = receiverUpiId;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    // ----------------------------------------------------------------
    // Getters & Setters
    // ----------------------------------------------------------------

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSenderUpiId() { return senderUpiId; }
    public void setSenderUpiId(String senderUpiId) { this.senderUpiId = senderUpiId; }

    public String getReceiverUpiId() { return receiverUpiId; }
    public void setReceiverUpiId(String receiverUpiId) { this.receiverUpiId = receiverUpiId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // ----------------------------------------------------------------
    // toString
    // ----------------------------------------------------------------

    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + id +
                ", senderUpiId='" + senderUpiId + '\'' +
                ", receiverUpiId='" + receiverUpiId + '\'' +
                ", amount=" + amount +
                ", createdAt=" + createdAt +
                '}';
    }
}
