package com.careerguidance.model;
import jakarta.persistence.*;
@Entity
public class SavedCareer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long userId; public Long careerId;
}
