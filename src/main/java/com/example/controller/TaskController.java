package com.example.controller;

import com.example.dto.TaskRequestDto;
import com.example.dto.TaskResponseDto;
import com.example.entity.Task;
import com.example.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController
{

    private final TaskService taskService;

@PostMapping
public Task createTask(@PathVariable Long userId, @RequestBody TaskRequestDto taskRequestDto)
{

    return taskService.createTask(userId,taskRequestDto);


}



}