package com.rahul.fitness.userservice;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(unique = true)
    private String email;

    protected User() {}
    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    @com.fasterxml.jackson.annotation.JsonIgnore   // never send it back
    private String password;

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}