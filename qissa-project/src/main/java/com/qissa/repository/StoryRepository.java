package com.qissa.repository;

import com.qissa.model.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface StoryRepository extends JpaRepository<Story, Long> {
    List<Story> findByAgeGroup(String ageGroup);
    List<Story> findByGenre(String genre);
    List<Story> findByLanguage(String language);
    List<Story> findByAuthorId(Long authorId);
    List<Story> findByIsPublishedTrue();

    @Query("SELECT s FROM Story s WHERE " +
            "(:ageGroup IS NULL OR s.ageGroup = :ageGroup) AND " +
            "(:genre IS NULL OR s.genre = :genre) AND " +
            "(:language IS NULL OR s.language = :language) AND " +
            "(:maxDuration IS NULL OR s.estimatedReadingTime <= :maxDuration) AND " +
            "s.isPublished = true")
    List<Story> findByFilters(@Param("ageGroup") String ageGroup,
                              @Param("genre") String genre,
                              @Param("language") String language,
                              @Param("maxDuration") Integer maxDuration);

    @Query("SELECT s FROM Story s WHERE s.ageGroup = :ageGroup " +
            "AND s.isPublished = true ORDER BY s.rating DESC, s.readCount DESC")
    List<Story> findRecommendedStories(@Param("ageGroup") String ageGroup);
}