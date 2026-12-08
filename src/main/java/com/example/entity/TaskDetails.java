package com.example.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.time.LocalDate;

@Entity
@Table(name = "task_details")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TaskDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Task reference is required")
    @OneToOne(fetch = FetchType.LAZY,orphanRemoval = true)
    @JoinColumn(name = "task_id", nullable = false, unique = true)
    @JsonBackReference
    private Task task;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    @FutureOrPresent(message = "End date must be today or in the future")
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    // cross-field check — startDate must be before endDate
    // add this in your Service layer:
    // if (details.getStartDate().isAfter(details.getEndDate()))
    //     throw new IllegalArgumentException("Start date must be before end date");
}
