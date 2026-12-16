
package com.shreya.riskengine.event;

import com.shreya.riskengine.entity.RiskLevel;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionCreatedEvent(
        Long id,
        BigDecimal amount,
        String currency,
        String channel,
        boolean international,
        int riskScore,
        RiskLevel riskLevel,
        boolean flagged,
        LocalDateTime createdAt
) {}
