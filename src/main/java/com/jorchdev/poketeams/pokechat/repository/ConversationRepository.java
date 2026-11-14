package com.jorchdev.poketeams.pokechat.repository;

import com.jorchdev.poketeams.pokechat.domain.Conversation;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface ConversationRepository extends ReactiveCrudRepository<Conversation, UUID> {
    Mono<Conversation> findByDirectKey(String directKey);

    @Query("""
    SELECT c.* FROM conversations c
    JOIN conversation_participants p ON p.conversation_id = c.id
    WHERE p.trainer_id = :trainerId AND p.hidden_at IS NULL
    ORDER BY c.created_at DESC
    """)
    Flux<Conversation> findAllByParticipant(UUID trainerId);

    @Modifying
    @Query("""
    DELETE FROM conversations c WHERE c.id = :conversationId
      AND NOT EXISTS (SELECT 1 FROM conversation_participants p
                      WHERE p.conversation_id = c.id AND p.hidden_at IS NULL)
    """)
    Mono<Long> deleteIfAllHidden(UUID conversationId);
}
