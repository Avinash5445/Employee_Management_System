package com.ems.repository;

import com.ems.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findAllByOrderByCreatedAtDesc();
    List<Task> findByCreatedByIdOrderByCreatedAtDesc(Long userId);
    List<Task> findByAssignedToIdOrderByCreatedAtDesc(Long userId);
}
