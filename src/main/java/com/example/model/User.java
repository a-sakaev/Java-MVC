package com.example.model;

import com.example.views.Views;
import com.fasterxml.jackson.annotation.JsonView;
import jakarta.persistence.*;
import com.example.model.Order;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonView(Views.UserSummary.class)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    @JsonView(Views.UserSummary.class)
    private String name;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false, unique = true)
    @JsonView(Views.UserSummary.class)
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(nullable = false)
    @JsonView(Views.UserDetails.class)
    private String address;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonView(Views.UserDetails.class)
    private List<Order> orders = new ArrayList<>();
}
