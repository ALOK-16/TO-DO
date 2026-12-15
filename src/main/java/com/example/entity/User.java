package com.example.entity;

import com.example.entity.type.AuthProvider;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;


@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be 3–50 characters")
    @Pattern(regexp ="^[a-zA-Z0-9_]+$",message = "Username can only contain letters, numbers, underscores")
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = true)   // nullable — OAuth users have no password
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String email;

    @Enumerated(EnumType.STRING)
    private AuthProvider provider;

    private String providerId;

    private String avatarUrl;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private LoginDetails loginDetails;

    @PrePersist
    public void prePersist() {
        if (this.loginDetails == null) {
            LoginDetails loginDetails = new LoginDetails();
            loginDetails.setUser(this);
            this.loginDetails = loginDetails;
        }
    }
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL,orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Task> tasks = new ArrayList<>();


    @OneToMany(mappedBy ="user",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<RefreshToken> refreshTokens=new ArrayList<>();

}
