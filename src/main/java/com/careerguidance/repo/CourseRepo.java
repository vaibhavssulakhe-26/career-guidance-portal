package com.careerguidance.repo;
import com.careerguidance.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CourseRepo extends JpaRepository<Course,Long> {}
