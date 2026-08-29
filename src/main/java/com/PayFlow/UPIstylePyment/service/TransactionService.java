package com.PayFlow.UPIstylePyment.service;

import com.PayFlow.UPIstylePyment.entity.Transaction;
import com.PayFlow.UPIstylePyment.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service layer for Transaction operations.
 *
 * For now, this just saves transaction records to the database.
 * Balance deduction logic is handled in UserService.sendMoney().
 */
@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    /**
     * Constructor injection with @Autowired.
     *
     * What Spring does at startup:
     * 1. @Service tells Spring to register this class as a bean
     * 2. Spring sees @Autowired on the constructor (or infers it automatically)
     * 3. Looks for a TransactionRepository bean in the ApplicationContext
     * 4. Finds it (created by Spring Data JPA from the interface)
     * 5. Calls this constructor with the repository instance
     * 6. TransactionService is now ready with its dependency injected
     *
     * Alternative injection styles (NOT recommended):
     * - Field injection: @Autowired private TransactionRepository repo;
     *   → harder to test, hides dependencies
     * - Setter injection: public void setRepo(TransactionRepository repo)
     *   → allows mutable dependencies, less clear
     *
     * Constructor injection is the Spring team's recommended approach.
     */
    @Autowired  // Optional in Spring Boot 4.3+ for single-constructor classes
    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /**
     * Saves a transaction record to the database.
     *
     * This method does NOT handle balance updates — it only persists
     * the transaction record. Balance logic is in UserService.sendMoney().
     *
     * @param transaction the transaction to save (senderUpiId, receiverUpiId, amount)
     * @return the saved transaction with generated ID and timestamp
     */
    public Transaction sendMoney(Transaction transaction) {
        if (transaction.getAmount() == null || transaction.getAmount() <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive.");
        }
        if (transaction.getSenderUpiId() == null || transaction.getSenderUpiId().isEmpty()) {
            throw new IllegalArgumentException("Sender UPI ID is required.");
        }
        if (transaction.getReceiverUpiId() == null || transaction.getReceiverUpiId().isEmpty()) {
            throw new IllegalArgumentException("Receiver UPI ID is required.");
        }
        return transactionRepository.save(transaction);
    }

    /**
     * Get all transactions in the system.
     */
    public java.util.List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    /**
     * Get a specific transaction by its ID.
     */
    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No transaction found with ID: " + id));
    }
}
