package com.parking.parkinglot.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotBlank(message = "The email is required.")
    @Email(message = "The email address is not valid.")
    @Size(max = 100, message = "The email must have at most 100 characters.")
    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @NotNull
    @Column(name = "password", nullable = false)
    private String password;

    @NotBlank(message = "The username is required.")
    @Size(max = 100, message = "The username must have at most 100 characters.")
    @Column(name = "username", unique = true, nullable = false, length = 100)
    private String username;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @OneToMany(mappedBy = "owner")
    private List<Cars> cars = new ArrayList<>();

    public List<Cars> getCars() {
        return cars;
    }

    public void setCars(List<Cars> cars) {
        this.cars = cars;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}