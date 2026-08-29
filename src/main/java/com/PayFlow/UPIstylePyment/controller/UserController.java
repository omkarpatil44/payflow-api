package com.PayFlow.UPIstylePyment.controller;

import com.PayFlow.UPIstylePyment.entity.User;
import com.PayFlow.UPIstylePyment.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller that exposes User-related endpoints.
 *
 * Base path: /users
 *
 * Endpoints:
 *   POST   /users                    — register a new user
 *   GET    /users                    — list all users
 *   GET    /users/{id}               — get user by database ID
 *   GET    /users/upi/{upiId}        — get user by UPI ID
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Register a new user.
     *
     * Request body (JSON):
     * {
     *   "name": "Alice",
     *   "upiId": "alice@payflow",
     *   "phoneNumber": "9876543210",
     *   "balance": 5000.0
     * }
     *
     * Returns 201 Created with the saved user (including generated ID).
     */
    @PostMapping
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        User saved = userService.registerUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * Get all registered users.
     * Returns 200 OK with a JSON array.
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Get a single user by their database ID.
     * Returns 200 OK, or 400 Bad Request if ID not found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    /**
     * Get a single user by their UPI ID.
     * Returns 200 OK, or 400 Bad Request if UPI ID not found.
     *
     * Example: GET /users/upi/alice@payflow
     * Note: @ must be URL-encoded as %40 → alice%40payflow
     */
    @GetMapping("/upi/{upiId}")
    public ResponseEntity<User> getUserByUpiId(@PathVariable String upiId) {
        return ResponseEntity.ok(userService.getUserByUpiId(upiId));
    }

    /**
     * Get all users whose balance is at or above the given threshold.
     * Uses a custom JPQL query.
     *
     * Example: GET /users/balance/above?min=3000
     * Returns all users with balance >= 3000
     */
    @GetMapping("/balance/above")
    public ResponseEntity<List<User>> getUsersWithBalanceAbove(
            @RequestParam("min") Double minBalance) {
        return ResponseEntity.ok(userService.getUsersWithBalanceAbove(minBalance));
    }
}
