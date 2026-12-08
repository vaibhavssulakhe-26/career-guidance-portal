package com.careerguidance.model;
import jakarta.persistence.*;
@Entity
public class Appointment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long userId;
    public String studentName; public String email; public String date; public String reason;
    public String status = "PENDING";
}
