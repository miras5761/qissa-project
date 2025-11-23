package com.qissa.repository;

import com.qissa.model.ChildProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ChildProfileRepository extends JpaRepository<ChildProfile, Long> {
    List<ChildProfile> findByParentId(Long parentId);
    Optional<ChildProfile> findByPin(String pin);

    @Query("SELECT c FROM ChildProfile c WHERE c.parent.id = :parentId AND c.isActive = true")
    List<ChildProfile> findActiveChildrenByParentId(@Param("parentId") Long parentId);
}