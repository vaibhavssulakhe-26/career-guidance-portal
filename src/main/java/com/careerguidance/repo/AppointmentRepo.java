package com.careerguidance.repo;
import com.careerguidance.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AppointmentRepo extends JpaRepository<Appointment,Long> {}
