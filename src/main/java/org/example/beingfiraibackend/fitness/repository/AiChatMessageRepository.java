package org.example.beingfiraibackend.fitness.repository;

import org.example.beingfiraibackend.fitness.entity.AiChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiChatMessageRepository extends JpaRepository<AiChatMessage, Long> {
    List<AiChatMessage> findAllByUser_IdOrderByCreatedAtAsc(Long userId);
}
