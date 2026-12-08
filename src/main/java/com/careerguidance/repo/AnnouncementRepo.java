package com.careerguidance.repo;
import com.careerguidance.model.Announcement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface AnnouncementRepo extends JpaRepository<Announcement,Long> {}
