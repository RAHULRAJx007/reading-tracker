package com.rahul.readingtracker.goal;

import com.rahul.readingtracker.config.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/goals")
public class YearlyGoalController {
    private final YearlyGoalService goalService;
    private final CurrentUser currentUser;

    public YearlyGoalController(YearlyGoalService goalService, CurrentUser currentUser) {
        this.goalService = goalService;
        this.currentUser = currentUser;
    }

    @PostMapping("/{year}")
    public GoalProgress setGoal(
            @PathVariable Integer year,
            @RequestParam Integer targetBooks,
            Authentication authentication) {
        Long userId = currentUser.id(authentication);
        YearlyGoal saved = goalService.setGoal(userId, year, targetBooks);

        return new GoalProgress(
                year,
                goalService.getCompletedBooks(userId, year),
                saved.getTargetBooks(),
                goalService.currentYear());
    }

    @GetMapping("/{year}")
    public GoalProgress getGoal(
            @PathVariable Integer year,
            Authentication authentication) {
        Long userId = currentUser.id(authentication);
        Integer target = goalService.getGoalTarget(userId, year);

        return new GoalProgress(
                year,
                goalService.getCompletedBooks(userId, year),
                target,
                goalService.currentYear());
    }

    public record GoalProgress(
            int year,
            int completedBooks,
            Integer targetBooks,
            int currentYear) {}
}
