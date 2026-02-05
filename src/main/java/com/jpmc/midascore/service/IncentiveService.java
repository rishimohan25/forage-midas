package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.model.Incentive;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.RestTemplate;

@Service
public class IncentiveService {
    private static final Logger logger = LoggerFactory.getLogger(IncentiveService.class);
    private static final String INCENTIVE_API_URL = "http://localhost:8080/incentive";

    private final RestTemplate restTemplate;

    public IncentiveService() {
        this.restTemplate = new RestTemplate();
    }

    public Incentive getIncentive(Transaction transaction) {
        try {
            Incentive incentive = restTemplate.postForObject(
                    INCENTIVE_API_URL,
                    transaction,
                    Incentive.class
            );
            logger.info("Received incentive {} for transaction from {} to {}",
                    incentive != null ? incentive.getAmount() : 0,
                    transaction.getSenderId(),
                    transaction.getRecipientId());
            return incentive;
        } catch (Exception e) {
            logger.error("Error calling incentive API", e);
            // Return zero incentive on error
            Incentive fallback = new Incentive();
            fallback.setAmount(0);
            return fallback;
        }
    }
}
