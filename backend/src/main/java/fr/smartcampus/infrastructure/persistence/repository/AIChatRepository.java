package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.AIChat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AIChatRepository extends JpaRepository<AIChat, Long> {

    Page<AIChat> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    Page<AIChat> findByUserIdAndChatTypeOrderByCreatedAtDesc(Long userId, String chatType, Pageable pageable);

    long countByUserId(Long userId);
}
