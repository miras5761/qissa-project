package com.qissa.repository;

import com.qissa.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.role = 'PARENT' AND u.id IN " +
            "(SELECT c.parent.id FROM ChildProfile c WHERE c.id = :childId)")
    Optional<User> findParentByChildId(@Param("childId") Long childId);
}