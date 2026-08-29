package com.PayFlow.UPIstylePyment.service;

import com.PayFlow.UPIstylePyment.entity.Transaction;
import com.PayFlow.UPIstylePyment.entity.User;
import com.PayFlow.UPIstylePyment.repository.TransactionRepository;
import com.PayFlow.UPIstylePyment.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic layer for PayFlow.
 *
 * All database mutations that must succeed or fail together
 * are wrapped in @Transactional so Hibernate rolls back on any exception.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    /**
     * Constructor injection using @Autowired.
     *
     * What Spring does at startup:
     * 1. Spring scans the classpath and finds @Service on this class
     * 2. Registers UserService as a bean in the ApplicationContext
     * 3. Sees the constructor requires UserRepository and TransactionRepository
     * 4. Looks for beans of those types in the ApplicationContext
     * 5. Finds UserRepository (registered by @Repository + @EnableJpaRepositories)
     *    and TransactionRepository (same)
     * 6. Calls this constructor with those repository beans as arguments
     * 7. The service is now "dependency injected" — fully wired and ready to use
     *
     * This is called "Inversion of Control" — Spring creates and connects
     * objects instead of you writing "new UserRepository()" manually.
     *
     * Note: @Autowired is optional on constructors if there's only one.
     * Spring Boot 4.3+ auto-wires single-constructor beans even without the annotation.
     */
    public UserService(UserRepository userRepository,
                       TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
    }

    // ----------------------------------------------------------------
    // Register
    // ----------------------------------------------------------------

    /**
     * Registers a new user after validating that the UPI ID
     * and phone number are not already taken.
     */
    @Transactional
    public User registerUser(User user) {
        if (userRepository.existsByUpiId(user.getUpiId())) {
            throw new IllegalArgumentException(
                    "UPI ID already registered: " + user.getUpiId());
        }
        if (userRepository.existsByPhoneNumber(user.getPhoneNumber())) {
            throw new IllegalArgumentException(
                    "Phone number already registered: " + user.getPhoneNumber());
        }
        if (user.getBalance() == null || user.getBalance() < 0) {
            throw new IllegalArgumentException(
                    "Opening balance must be zero or positive.");
        }
        return userRepository.save(user);
    }

    // ----------------------------------------------------------------
    // Lookup
    // ----------------------------------------------------------------

    /** Fetch a user by their auto-generated database ID. */
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No user found with ID: " + id));
    }

    /** Fetch a user by their UPI ID (e.g. alice@payflow). */
    public User getUserByUpiId(String upiId) {
        return userRepository.findByUpiId(upiId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No user found with UPI ID: " + upiId));
    }

    /** Return every registered user in the system. */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Find all users whose balance is at or above the given threshold.
     * Uses a custom JPQL query defined in UserRepository.
     */
    public List<User> getUsersWithBalanceAbove(Double minBalance) {
        if (minBalance == null || minBalance < 0) {
            throw new IllegalArgumentException("Minimum balance must be zero or positive.");
        }
        return userRepository.findUsersWithBalanceAbove(minBalance);
    }

    // ----------------------------------------------------------------
    // Send money
    // ----------------------------------------------------------------

    /**
     * Transfers {@code amount} from the sender's wallet to the receiver's wallet.
     *
     * Rules enforced:
     *  - Amount must be positive.
     *  - Sender must have sufficient balance.
     *  - Sender and receiver must both exist.
     *  - Sender cannot send money to themselves.
     *
     * Both the balance updates and the transaction record are saved inside
     * a single @Transactional boundary — either all three writes succeed
     * or none of them do.
     */
    @Transactional
    public Transaction sendMoney(String senderUpiId, String receiverUpiId, Double amount) {
        if (amount == null || amount <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive.");
        }
        if (senderUpiId.equals(receiverUpiId)) {
            throw new IllegalArgumentException("Sender and receiver cannot be the same.");
        }

        User sender = getUserByUpiId(senderUpiId);
        User receiver = getUserByUpiId(receiverUpiId);

        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException(
                    "Insufficient balance. Available: " + sender.getBalance());
        }

        // Debit sender, credit receiver
        sender.setBalance(sender.getBalance() - amount);
        receiver.setBalance(receiver.getBalance() + amount);

        userRepository.save(sender);
        userRepository.save(receiver);

        // Persist the transaction record
        Transaction transaction = new Transaction();
        transaction.setSenderUpiId(senderUpiId);
        transaction.setReceiverUpiId(receiverUpiId);
        transaction.setAmount(amount);

        return transactionRepository.save(transaction);
    }
}
