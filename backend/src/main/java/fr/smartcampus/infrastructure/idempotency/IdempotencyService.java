package fr.smartcampus.infrastructure.idempotency;

import fr.smartcampus.domain.entity.IdempotencyKey;
import fr.smartcampus.infrastructure.persistence.repository.IdempotencyKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotencyService {

    private static final long IDEMPOTENCY_TTL_MS = 24 * 60 * 60 * 1000; // 24 hours

    private final IdempotencyKeyRepository idempotencyKeyRepository;

    public Optional<IdempotencyKey> getExistingResponse(String idempotencyKey) {
        return idempotencyKeyRepository.findByIdempotencyKey(idempotencyKey)
                .filter(entry -> entry.getExpiresAt() > System.currentTimeMillis());
    }

    @Transactional
    public void storeResponse(String idempotencyKey, String method, String uri,
                              int status, String responseBody, String responseHeaders) {
        long now = System.currentTimeMillis();
        idempotencyKeyRepository.save(IdempotencyKey.builder()
                .idempotencyKey(idempotencyKey)
                .requestMethod(method)
                .requestUri(uri)
                .responseStatus(status)
                .responseBody(responseBody)
                .responseHeaders(responseHeaders)
                .createdAt(now)
                .expiresAt(now + IDEMPOTENCY_TTL_MS)
                .build());
    }

    @Transactional
    public void cleanupExpired() {
        idempotencyKeyRepository.deleteExpired(System.currentTimeMillis());
    }
}
