package com.qissa.repository;

import com.qissa.model.ReadingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReadingProgressRepository extends JpaRepository<ReadingProgress, Long> {
    Optional<ReadingProgress> findByChildIdAndStoryId(Long childId, Long storyId);
    List<ReadingProgress> findByChildId(Long childId);
    List<ReadingProgress> findByChildIdAndCompletedTrue(Long childId);

    @Query("SELECT COUNT(rp) FROM ReadingProgress rp WHERE rp.child.id = :childId AND rp.completed = true")
    Long countCompletedStoriesByChildId(@Param("childId") Long childId);

    @Query("SELECT SUM(rp.readingTime) FROM ReadingProgress rp WHERE rp.child.id = :childId")
    Integer sumReadingTimeByChildId(@Param("childId") Long childId);
}