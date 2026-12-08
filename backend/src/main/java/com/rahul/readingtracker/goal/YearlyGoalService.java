package com.rahul.readingtracker.goal;

import com.rahul.readingtracker.auth.User;
import com.rahul.readingtracker.auth.UserRepository;
import com.rahul.readingtracker.book.UserBookRepository;
import com.rahul.readingtracker.common.NotFoundException;
import java.time.LocalDate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class YearlyGoalService {
    private final YearlyGoalRepository goalRepository;
    private final UserRepository userRepository;
    private final UserBookRepository userBookRepository;

    public YearlyGoalService(
            YearlyGoalRepository goalRepository,
            UserRepository userRepository,
            UserBookRepository userBookRepository) {
        this.goalRepository = goalRepository;
        this.userRepository = userRepository;
        this.userBookRepository = userBookRepository;
    }

    @Transactional
    public YearlyGoal setGoal(Long userId, Integer year, Integer targetBooks) {
        if (year == null || year < 2000 || year > 2200) {
            throw new IllegalArgumentException("Year must be between 2000 and 2200");
        }
        if (targetBooks == null || targetBooks <= 0) {
            throw new IllegalArgumentException("Target books must be greater than zero");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        YearlyGoal goal = goalRepository.findByUserIdAndGoalYear(userId, year)
                .orElseGet(() -> new YearlyGoal(user, year, targetBooks));
        goal.setTargetBooks(targetBooks);
        return goalRepository.save(goal);
    }

    @Transactional(readOnly = true)
    public int getCompletedBooks(Long userId, Integer year) {
        if (year == null || year < 2000 || year > 2200) {
            throw new IllegalArgumentException("Year must be between 2000 and 2200");
        }

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = startDate.plusYears(1);

        return Math.toIntExact(
                userBookRepository.countFinishedByUserBetween(userId, startDate, endDate));
    }

    public Integer currentYear() {
        return LocalDate.now().getYear();
    }

    @Transactional(readOnly = true)
    public Integer getGoalTarget(Long userId, Integer year) {
        if (year == null || year < 2000 || year > 2200) {
            throw new IllegalArgumentException("Year must be between 2000 and 2200");
        }

        return goalRepository.findByUserIdAndGoalYear(userId, year)
                .map(YearlyGoal::getTargetBooks)
                .orElse(null);
    }
}
