package com.careerguidance.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
@Entity @Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String name; public String username; public String email;
    @JsonIgnore public String password;
    public String role = "STUDENT";
}
