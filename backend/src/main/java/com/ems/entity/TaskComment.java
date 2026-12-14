package com.ems.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/** A message in a task's conversation. {@code parent} makes it a threaded reply. */
@Entity
@Table(name = "task_comments", indexes = @Index(name = "idx_comments_task", columnList = "task_id"))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TaskComment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private TaskComment parent;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() { createdAt = Instant.now(); }
}
