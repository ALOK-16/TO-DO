package com.example.repo;

import com.example.entity.Task;
import com.example.entity.TaskDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskDetailsRepository extends JpaRepository<TaskDetails,Long>
{
    Optional<TaskDetails> findByTask(Task task);
}
