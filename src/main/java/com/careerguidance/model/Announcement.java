package com.careerguidance.model;
import jakarta.persistence.*;
@Entity
public class Announcement {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title;
    @Column(length=2000) public String message;
}
