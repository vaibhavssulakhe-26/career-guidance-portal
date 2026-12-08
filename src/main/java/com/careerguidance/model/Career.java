package com.careerguidance.model;
import jakarta.persistence.*;
@Entity
public class Career {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title;
    public Long categoryId;
    public String categoryName;
    @Column(length=3000) public String description;
    @Column(length=2000) public String skills;
    @Column(length=2000) public String qualifications;
    @Column(length=2000) public String trainingRoutes;
    public String salaryOutlook;
}
