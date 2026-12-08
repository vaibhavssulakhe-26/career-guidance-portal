package com.careerguidance.model;
import jakarta.persistence.*;
@Entity
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String name; public String provider; public String duration;
    public Long careerId;
    @Column(length=2000) public String description;
}
