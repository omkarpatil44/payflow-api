package com.PayFlow.UPIstylePyment.controller;

import com.PayFlow.UPIstylePyment.entity.Transaction;
import com.PayFlow.UPIstylePyment.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller that exposes Transaction-related endpoints.
 *
 * Base path: /transactions
 *
 * Endpoints:
 *   POST /transactions    — send money from one user to another
 */
@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final UserService userService;

    public TransactionController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Send money between two PayFlow users.
     *
     * Request body (JSON):
     * {
     *   "senderUpiId":   "alice@payflow",
     *   "receiverUpiId": "bob@payflow",
     *   "amount":        500.0
     * }
     *
     * Returns 201 Created with the persisted Transaction record.
     * Returns 400 Bad Request if validation fails (insufficient balance,
     * unknown UPI ID, self-transfer, non-positive amount, etc.).
     */
    @PostMapping
    public ResponseEntity<Transaction> sendMoney(@RequestBody Map<String, Object> body) {
        String senderUpiId   = (String) body.get("senderUpiId");
        String receiverUpiId = (String) body.get("receiverUpiId");
        Double amount        = Double.valueOf(body.get("amount").toString());

        Transaction transaction = userService.sendMoney(senderUpiId, receiverUpiId, amount);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }
}
