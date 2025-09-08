package com.example.Chat.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.Chat.entity.DmMessage;

public interface DmMessageRepository extends JpaRepository<DmMessage, Long> {

    @Query("""
        SELECT m FROM DmMessage m
         WHERE ((m.fromUserArn = :a AND m.toUserArn = :b)
             OR (m.fromUserArn = :b AND m.toUserArn = :a))
         ORDER BY m.createdAt DESC, m.id DESC
    """)
    List<DmMessage> findConversation(@Param("a") String userA,
                                     @Param("b") String userB,
                                     Pageable pageable);
}
