package com.ems.repository;

import com.ems.entity.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskCommentRepository extends JpaRepository<TaskComment, Long> {
    List<TaskComment> findByTaskIdOrderByCreatedAtAsc(Long taskId);
    long countByTaskId(Long taskId);
    boolean existsByParentId(Long parentId);

    /** Breaks self-references so a whole task (with its threads) can be deleted without FK violations. */
    @Modifying(flushAutomatically = true)
    @Query("update TaskComment c set c.parent = null where c.task.id = :taskId")
    void detachParents(@Param("taskId") Long taskId);
}
