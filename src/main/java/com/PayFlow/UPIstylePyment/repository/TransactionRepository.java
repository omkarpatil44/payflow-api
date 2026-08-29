package com.PayFlow.UPIstylePyment.repository;

import com.PayFlow.UPIstylePyment.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for Transaction.
 *
 * Derived queries let us fetch a user's full history
 * (as sender or receiver) without writing any SQL.
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    // All transactions sent by a given UPI ID
    List<Transaction> findBySenderUpiId(String senderUpiId);

    // All transactions received by a given UPI ID
    List<Transaction> findByReceiverUpiId(String receiverUpiId);
}
