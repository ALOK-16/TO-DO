package com.example.controller;

import com.example.dto.PageResponse;
import com.example.dto.TaskRequestDto;
import com.example.dto.TaskResponseDto;
import com.example.dto.TaskUpdateDto;
import com.example.entity.Task;
import com.example.securityconfig.UserDetail;
import com.example.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponseDto create(@AuthenticationPrincipal UserDetail me,
                                  @Valid @RequestBody TaskRequestDto dto) {
        return taskService.createTask(me.getId(), dto);
    }

    @GetMapping
    public PageResponse<TaskResponseDto> list(@AuthenticationPrincipal UserDetail me,
                                              @RequestParam(required = false) String q,
                                              @RequestParam(required = false) String category,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(defaultValue = "id") String sortBy,
                                              @RequestParam(defaultValue = "desc") String dir) {
        return taskService.getMyTasks(me.getId(), q, category, from, to, page, size, sortBy, dir);
    }

    @GetMapping("/categories")
    public List<String> categories(@AuthenticationPrincipal UserDetail me) {
        return taskService.getMyCategories(me.getId());
    }

    @GetMapping("/{id}")
    public TaskResponseDto get(@AuthenticationPrincipal UserDetail me, @PathVariable Long id) {
        return taskService.getMyTask(me.getId(), id);
    }

    @PutMapping("/{id}")
    public TaskResponseDto update(@AuthenticationPrincipal UserDetail me, @PathVariable Long id,
                                  @Valid @RequestBody TaskUpdateDto dto) {
        return taskService.updateMyTask(me.getId(), id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal UserDetail me, @PathVariable Long id) {
        taskService.deleteMyTask(me.getId(), id);
    }
}