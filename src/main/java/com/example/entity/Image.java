package com.example.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "images")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Image {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Task reference is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    @JsonBackReference
    private Task task;


    @Column(nullable = false)
    private String url;

    @Column(name = "original_name")
    private String originalName;

    @NotBlank(message = "Content type is required")
   // @Pattern(regexp = "^image/(jpeg|png|gif|webp|svg+xml)$",
    //        message = "Only jpeg, png, gif, webp, svg allowed")
    @Column(name = "content_type", length = 50)
    private String contentType;

    @NotNull(message = "File size is required")
    @Min(value = 1024, message = "File size must be greater than 0")
    @Max(value = 104_857_600, message = "File size must not exceed 100MB")
    private Long size; // bytes — 5MB max = 5 * 1024 * 1024

}