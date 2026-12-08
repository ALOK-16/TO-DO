package com.example.service;


import com.example.dto.TaskRequestDto;
import com.example.entity.Task;
import com.example.entity.TaskDetails;
import com.example.entity.User;
import com.example.repo.TaskRepository;
import com.example.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class TaskService
{
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;


    public Task createTask(Long userId, TaskRequestDto taskRequestDto)
    {
        User user=userRepository.findById(userId).orElseThrow(()-> new UsernameNotFoundException("uSer not Found"));

        Task task=new Task();
        task.setUser(user);
        task.setCategory(taskRequestDto.getCategory());
        task.setTitle(taskRequestDto.getTitle());
        task.setDescription(taskRequestDto.getDescription());
        task.setLink(taskRequestDto.getLink());

        if (taskRequestDto.getTaskDetails() == null) {
            throw new IllegalArgumentException("TaskDetails is required");
        }


        TaskDetails details=new TaskDetails();
        details.setStartDate(taskRequestDto.getTaskDetails().getStartDate());
        details.setEndDate(taskRequestDto.getTaskDetails().getEndDate());

        task.setTaskDetails(details);
        details.setTask(task);

        return taskRepository.save(task);



    }
}