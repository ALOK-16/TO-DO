package com.example.repo;

import com.example.entity.Task;
import com.example.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @EntityGraph(attributePaths = "taskDetails")
    Page<Task> findByUserId(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = "taskDetails")
    Page<Task> findByUserIdAndCategory(Long userId, String category, Pageable pageable);

    @EntityGraph(attributePaths = "taskDetails")
    Optional<Task> findByIdAndUserId(Long id, Long userId);


    @EntityGraph(attributePaths = "taskDetails")
    Page<Task> findAll(Specification<Task> spec, Pageable pageable);


    @Query("select distinct t.category from Task t where t.user.id = :userId order by t.category")
    List<String> findCategoriesByUserId(@Param("userId") Long userId);
}