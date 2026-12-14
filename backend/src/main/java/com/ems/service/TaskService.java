package com.ems.service;

import com.ems.config.AppClock;
import com.ems.dto.Dtos.*;
import com.ems.entity.*;
import com.ems.exception.ApiException;
import com.ems.mapper.Mappers;
import com.ems.repository.TaskCommentRepository;
import com.ems.repository.TaskRepository;
import com.ems.repository.UserRepository;
import com.ems.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Task rules:
 *  - ADMIN/MANAGER create tasks and assign them to active EMPLOYEEs.
 *  - Visible to: admin, the creator, and the assignee.
 *  - Edit/assign/delete: admin or the creator. Status change + comments: anyone who can view.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class TaskService {
    private final TaskRepository tasks;
    private final TaskCommentRepository comments;
    private final UserRepository users;
    private final CurrentUser current;
    private final AppClock clock;

    @Transactional(readOnly = true)
    public List<TaskResponse> list(TaskStatus status) {
        User me = current.get();
        List<Task> list = switch (me.getRole()) {
            case ADMIN -> tasks.findAllByOrderByCreatedAtDesc();
            case MANAGER -> tasks.findByCreatedByIdOrderByCreatedAtDesc(me.getId());
            case EMPLOYEE -> tasks.findByAssignedToIdOrderByCreatedAtDesc(me.getId());
        };
        return list.stream().filter(t -> status == null || t.getStatus() == status).map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse get(Long id) {
        return toResponse(viewable(id, current.get()));
    }

    public TaskResponse create(TaskRequest r) {
        User me = current.get();
        if (r.dueDate().isBefore(clock.today())) throw ApiException.badRequest("Due date cannot be in the past");
        Task t = Task.builder().title(r.title().trim()).description(blankToNull(r.description()))
                .priority(r.priority()).status(TaskStatus.TODO).dueDate(r.dueDate())
                .createdBy(me).assignedTo(assignee(r.assignedToId())).build();
        return toResponse(tasks.save(t));
    }

    public TaskResponse update(Long id, TaskRequest r) {
        Task t = manageable(id, current.get());
        t.setTitle(r.title().trim());
        t.setDescription(blankToNull(r.description()));
        t.setPriority(r.priority());
        t.setDueDate(r.dueDate());
        if (!t.getAssignedTo().getId().equals(r.assignedToId())) t.setAssignedTo(assignee(r.assignedToId()));
        return toResponse(tasks.save(t));
    }

    public TaskResponse assign(Long id, AssignRequest r) {
        Task t = manageable(id, current.get());
        t.setAssignedTo(assignee(r.assignedToId()));
        return toResponse(tasks.save(t));
    }

    public TaskResponse changeStatus(Long id, StatusRequest r) {
        Task t = viewable(id, current.get());
        t.setStatus(r.status());
        return toResponse(tasks.save(t));
    }

    public void delete(Long id) {
        Task t = manageable(id, current.get());
        comments.detachParents(t.getId());
        tasks.delete(t);
    }

    // ---- conversation ----

    @Transactional(readOnly = true)
    public List<CommentResponse> listComments(Long taskId) {
        viewable(taskId, current.get());
        return comments.findByTaskIdOrderByCreatedAtAsc(taskId).stream().map(Mappers::comment).toList();
    }

    public CommentResponse addComment(Long taskId, CommentRequest r) {
        User me = current.get();
        Task t = viewable(taskId, me);
        TaskComment parent = null;
        if (r.parentId() != null) {
            parent = comments.findById(r.parentId())
                    .filter(c -> c.getTask().getId().equals(taskId))
                    .orElseThrow(() -> ApiException.badRequest("Parent comment does not belong to this task"));
        }
        TaskComment c = TaskComment.builder().task(t).author(me).parent(parent).message(r.message().trim()).build();
        return Mappers.comment(comments.save(c));
    }

    public void deleteComment(Long taskId, Long commentId) {
        User me = current.get();
        viewable(taskId, me);
        TaskComment c = comments.findById(commentId).filter(x -> x.getTask().getId().equals(taskId))
                .orElseThrow(() -> ApiException.notFound("Comment not found"));
        if (me.getRole() != Role.ADMIN && !c.getAuthor().getId().equals(me.getId())) {
            throw ApiException.forbidden("You can only delete your own comments");
        }
        if (comments.existsByParentId(commentId)) throw ApiException.conflict("Cannot delete a comment that has replies");
        comments.delete(c);
    }

    // ---- helpers ----

    private Task find(Long id) {
        return tasks.findById(id).orElseThrow(() -> ApiException.notFound("Task " + id + " not found"));
    }

    private Task viewable(Long id, User me) {
        Task t = find(id);
        boolean ok = me.getRole() == Role.ADMIN || t.getCreatedBy().getId().equals(me.getId())
                || t.getAssignedTo().getId().equals(me.getId());
        if (!ok) throw ApiException.forbidden("You do not have access to this task");
        return t;
    }

    private Task manageable(Long id, User me) {
        Task t = viewable(id, me);
        if (me.getRole() != Role.ADMIN && !t.getCreatedBy().getId().equals(me.getId())) {
            throw ApiException.forbidden("Only the task creator or an admin can modify this task");
        }
        return t;
    }

    private User assignee(Long id) {
        User u = users.findById(id).orElseThrow(() -> ApiException.badRequest("Assignee not found"));
        if (u.getRole() != Role.EMPLOYEE || !u.isActive()) {
            throw ApiException.badRequest("Tasks can only be assigned to active employees");
        }
        return u;
    }

    private TaskResponse toResponse(Task t) {
        boolean overdue = t.getStatus() != TaskStatus.DONE && t.getDueDate().isBefore(clock.today());
        return new TaskResponse(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(), t.getPriority(),
                t.getDueDate(), overdue, t.getCreatedBy().getId(), t.getCreatedBy().getFullName(),
                t.getAssignedTo().getId(), t.getAssignedTo().getFullName(), comments.countByTaskId(t.getId()),
                t.getCreatedAt(), t.getUpdatedAt());
    }

    private static String blankToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
