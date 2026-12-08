package com.careerguidance.repo;
import com.careerguidance.model.SavedCareer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SavedCareerRepo extends JpaRepository<SavedCareer,Long> {
    List<SavedCareer> findByUserId(Long userId);
    void deleteByUserIdAndCareerId(Long userId, Long careerId);
}
