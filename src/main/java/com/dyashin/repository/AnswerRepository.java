package com.dyashin.repository;

import com.dyashin.entity.Answer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AnswerRepository extends JpaRepository<Answer,Long> {
    Optional<Answer> findByAttemptIdAndQuestionId(Long attemptId,Long questionId);

    List<Answer> findAllByAttemptId(Long id);
}
