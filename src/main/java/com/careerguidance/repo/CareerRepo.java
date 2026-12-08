package com.careerguidance.repo;
import com.careerguidance.model.Career;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CareerRepo extends JpaRepository<Career,Long> {}
