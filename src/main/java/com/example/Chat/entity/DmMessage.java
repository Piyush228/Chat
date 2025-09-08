package com.example.Chat.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "dm_messages", indexes = {
        @Index(name = "idx_dm_pair_time", columnList = "fromUserArn,toUserArn,createdAt")
})
@Getter
@Setter
@NoArgsConstructor
public class DmMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fromUserArn;

    @Column(nullable = false)
    private String toUserArn;

    @Column(nullable = false, length = 5000)
    private String content;

    @Column(nullable = false)
    private String type = "STANDARD";

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
