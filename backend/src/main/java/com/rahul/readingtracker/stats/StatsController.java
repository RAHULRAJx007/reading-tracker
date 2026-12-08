package com.rahul.readingtracker.stats;

import com.rahul.readingtracker.config.CurrentUser;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {
    private final StatsService statsService;
    private final CurrentUser currentUser;

    public StatsController(StatsService statsService, CurrentUser currentUser) {
        this.statsService = statsService;
        this.currentUser = currentUser;
    }

    @GetMapping("/monthly")
    public List<StatsService.MonthlyStats> monthly(
            Authentication authentication,
            @RequestParam int year) {
        return statsService.monthly(currentUser.id(authentication), year);
    }

    @GetMapping("/average-rating")
    public AverageRating averageRating(Authentication authentication) {
        return new AverageRating(
                statsService.averageRating(currentUser.id(authentication)));
    }

    public record AverageRating(double value) {}
}