package com.jpmc.midascore.service;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.model.Incentive;
import com.jpmc.midascore.repository.TransactionRecordRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class TransactionService {
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);

    @Autowired
    private UserRepository userRecordRepository;

    @Autowired
    private TransactionRecordRepository transactionRecordRepository;

    @Autowired
    private IncentiveService incentiveService;

    @Transactional
    public void processTransaction(Transaction transaction) {
        // Validate sender
        Optional<UserRecord> senderOpt = Optional.ofNullable(userRecordRepository.findById(transaction.getSenderId()));
        if (senderOpt.isEmpty()) {
            logger.warn("Invalid sender ID: {}", transaction.getSenderId());
            return;
        }

        // Validate recipient
        Optional<UserRecord> recipientOpt = Optional.ofNullable(userRecordRepository.findById(transaction.getRecipientId()));
        if (recipientOpt.isEmpty()) {
            logger.warn("Invalid recipient ID: {}", transaction.getRecipientId());
            return;
        }

        UserRecord sender = senderOpt.get();
        UserRecord recipient = recipientOpt.get();

        // Validate sender has sufficient balance
        if (sender.getBalance() < transaction.getAmount()) {
            logger.warn("Insufficient balance for sender {}: balance={}, amount={}",
                    sender.getId(), sender.getBalance(), transaction.getAmount());
            return;
        }

        Incentive incentive = incentiveService.getIncentive(transaction);
        float incentiveAmount = incentive != null ? incentive.getAmount() : 0;
        // Process valid transaction
        sender.setBalance(sender.getBalance() - transaction.getAmount());
        recipient.setBalance(recipient.getBalance() + transaction.getAmount());

        // Save updated users
        userRecordRepository.save(sender);
        userRecordRepository.save(recipient);

        // Record transaction
        TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(),incentiveAmount);
        transactionRecordRepository.save(record);

        logger.info("Processed transaction: {} sent {} to {} (incentive: {})",
                sender.getId(), transaction.getAmount(), recipient.getId(), incentiveAmount);
    }
}
