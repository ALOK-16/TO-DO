package com.example.service;


import com.example.dto.*;
import com.example.entity.Attachment;
import com.example.entity.Task;
import com.example.entity.TaskDetails;
import com.example.entity.User;
import com.example.file.FileStorageService;
import com.example.repo.TaskRepository;
import com.example.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TaskService {

    private static final Map<String, String> SORTABLE = Map.of(
            "id", "id",
            "title", "title",
            "category", "category",
            "startDate", "taskDetails.startDate",
            "endDate", "taskDetails.endDate");

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final FileStorageService storage;

    @Transactional
    public TaskResponseDto createTask(Long userId, TaskRequestDto dto) {
        TaskDetailsDto d = dto.getTaskDetails();
        checkDates(d.getStartDate(), d.getEndDate());

        Task task = new Task();
        task.setUser(userRepository.getReferenceById(userId));
        task.setCategory(dto.getCategory().trim());
        task.setTitle(dto.getTitle().trim());
        task.setDescription(dto.getDescription());
        task.setLink(dto.getLink());

        TaskDetails details = new TaskDetails();
        details.setStartDate(d.getStartDate());
        details.setEndDate(d.getEndDate());
        details.setTask(task);
        task.setTaskDetails(details);

        return toDto(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponseDto> getMyTasks(Long userId, String q, String category,
                                                    LocalDate from, LocalDate to,
                                                    int page, int size, String sortBy, String dir) {
        if (from != null && to != null && from.isAfter(to))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "'from' must be on or before 'to'");

        size = Math.min(Math.max(size, 1), 50);
        page = Math.max(page, 0);
        String prop = SORTABLE.getOrDefault(sortBy, "id");
        Sort sort = "asc".equalsIgnoreCase(dir) ? Sort.by(prop).ascending() : Sort.by(prop).descending();

        Page<Task> result = taskRepository.findAll(
                TaskSpecs.search(userId, q, category, from, to), PageRequest.of(page, size, sort));

        return PageResponse.of(result.map(this::toDto));
    }

    @Transactional(readOnly = true)
    public List<String> getMyCategories(Long userId) {
        return taskRepository.findCategoriesByUserId(userId);
    }

    @Transactional(readOnly = true)
    public TaskResponseDto getMyTask(Long userId, Long taskId) {
        return toDto(findOwned(userId, taskId));
    }

    @Transactional
    public TaskResponseDto updateMyTask(Long userId, Long taskId, TaskUpdateDto dto) {
        checkDates(dto.getStartDate(), dto.getEndDate());
        Task task = findOwned(userId, taskId);

        task.setCategory(dto.getCategory().trim());
        task.setTitle(dto.getTitle().trim());
        task.setDescription(dto.getDescription());
        task.setLink(dto.getLink());

        TaskDetails details = task.getTaskDetails();
        if (details == null) {
            details = new TaskDetails();
            details.setTask(task);
            task.setTaskDetails(details);
        }
        details.setStartDate(dto.getStartDate());
        details.setEndDate(dto.getEndDate());

        return toDto(task);                                        // dirty checking saves it on commit
    }

    @Transactional
    public void deleteMyTask(Long userId, Long taskId) {
        Task task = findOwned(userId, taskId);
        List<String> files = task.getAttachments().stream().map(Attachment::getStoredName).toList();
        taskRepository.delete(task);
        AttachmentService.afterCommit(() -> files.forEach(storage::delete));   // remove files only if the DB commit succeeds
    }

    // 404 for both "doesn't exist" and "not yours", so ids can't be probed
    private Task findOwned(Long userId, Long taskId) {
        return taskRepository.findByIdAndUserId(taskId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found"));
    }

    private void checkDates(LocalDate start, LocalDate end) {
        if (start.isAfter(end))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date must be on or before end date");
    }

    private TaskResponseDto toDto(Task t) {
        TaskDetails d = t.getTaskDetails();
        return TaskResponseDto.builder()
                .id(t.getId())
                .category(t.getCategory())
                .title(t.getTitle())
                .description(t.getDescription())
                .link(t.getLink())
                .startDate(d != null ? d.getStartDate() : null)
                .endDate(d != null ? d.getEndDate() : null)
                .attachments(t.getAttachments().stream()
                        .map(a -> AttachmentService.toDto(t.getId(), a)).toList())
                .build();
    }
}