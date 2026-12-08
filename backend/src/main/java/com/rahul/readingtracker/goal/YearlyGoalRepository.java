package com.rahul.readingtracker.goal;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface YearlyGoalRepository extends JpaRepository<YearlyGoal, Long> {
    Optional<YearlyGoal> findByUserIdAndGoalYear(Long userId, Integer goalYear);
}