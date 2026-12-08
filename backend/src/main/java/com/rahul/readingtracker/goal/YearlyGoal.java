package com.rahul.readingtracker.goal;

import com.rahul.readingtracker.auth.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "yearly_goals",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_yearly_goals_user_year",
        columnNames = {"user_id", "goal_year"}
    )
)
public class YearlyGoal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "goal_year", nullable = false)
    private Integer goalYear;

    @Column(name = "target_books", nullable = false)
    private Integer targetBooks;

    protected YearlyGoal() {}

    public YearlyGoal(User user, Integer goalYear, Integer targetBooks) {
        this.user = user;
        this.goalYear = goalYear;
        this.targetBooks = targetBooks;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Integer getGoalYear() { return goalYear; }
    public Integer getTargetBooks() { return targetBooks; }

    public void setTargetBooks(Integer targetBooks) {
        this.targetBooks = targetBooks;
    }
}