package com.ems.controller;

import com.ems.dto.Dtos.*;
import com.ems.entity.TaskStatus;
import com.ems.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks & Communication")
public class TaskController {
    private final TaskService service;

    @GetMapping
    @Operation(summary = "Tasks visible to me (employee: assigned to me, manager: created by me, admin: all)")
    public List<TaskResponse> list(@RequestParam(required = false) TaskStatus status) { return service.list(status); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Create a task and assign it to an employee")
    public TaskResponse create(@Valid @RequestBody TaskRequest r) { return service.create(r); }

    @GetMapping("/{id}")
    public TaskResponse get(@PathVariable Long id) { return service.get(id); }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody TaskRequest r) { return service.update(id, r); }

    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public TaskResponse assign(@PathVariable Long id, @Valid @RequestBody AssignRequest r) { return service.assign(id, r); }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update progress (assignee, creator or admin)")
    public TaskResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest r) { return service.changeStatus(id, r); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public void delete(@PathVariable Long id) { service.delete(id); }

    @GetMapping("/{id}/comments")
    @Operation(summary = "Conversation on a task (flat list; use parentId to build threads)")
    public List<CommentResponse> comments(@PathVariable Long id) { return service.listComments(id); }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Post a message or threaded reply on a task")
    public CommentResponse addComment(@PathVariable Long id, @Valid @RequestBody CommentRequest r) {
        return service.addComment(id, r);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id, @PathVariable Long commentId) { service.deleteComment(id, commentId); }
}
