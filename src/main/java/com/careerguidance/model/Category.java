package com.careerguidance.model;
import jakarta.persistence.*;
@Entity
public class Category {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String name;
    @Column(length=1000) public String description;
}
