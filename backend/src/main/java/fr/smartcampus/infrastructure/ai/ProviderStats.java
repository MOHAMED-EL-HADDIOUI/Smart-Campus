package fr.smartcampus.infrastructure.ai;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Data
@Builder
public class ProviderStats {

    @Builder.Default
    private final AtomicInteger totalRequests = new AtomicInteger(0);

    @Builder.Default
    private final AtomicInteger failedRequests = new AtomicInteger(0);

    @Builder.Default
    private final AtomicLong totalTokens = new AtomicLong(0);

    @Builder.Default
    private final AtomicLong totalCostMicros = new AtomicLong(0);

    @Builder.Default
    private final AtomicInteger rateLimitRemaining = new AtomicInteger(Integer.MAX_VALUE);

    public void recordSuccess(int tokens, BigDecimal costPerToken) {
        totalRequests.incrementAndGet();
        totalTokens.addAndGet(tokens);
        long costMicros = costPerToken.multiply(BigDecimal.valueOf(1_000_000)).longValue();
        totalCostMicros.addAndGet(costMicros);
    }

    public void recordFailure() {
        totalRequests.incrementAndGet();
        failedRequests.incrementAndGet();
    }

    public double getFailureRate() {
        int total = totalRequests.get();
        return total == 0 ? 0.0 : (double) failedRequests.get() / total;
    }

    public BigDecimal getTotalCost() {
        return BigDecimal.valueOf(totalCostMicros.get()).divide(BigDecimal.valueOf(1_000_000));
    }

    public boolean isRateLimited() {
        return rateLimitRemaining.get() <= 0;
    }
}
