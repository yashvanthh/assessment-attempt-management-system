package com.dyashin.repository;

import com.dyashin.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttemptRepository extends JpaRepository<Attempt,Long> {
    boolean existsByUserIdAndIsActiveTrue(Long userId);
    Optional<Attempt> findByUserIdAndIsActiveTrue(Long userId);
    @Query("SELECT a FROM Attempt a WHERE a.endTime < CURRENT_TIMESTAMP AND a.attemptState = com.dyashin.modals.AttemptState.IN_PROGRESS")
    List<Attempt> findExpiredAttempts();
}
