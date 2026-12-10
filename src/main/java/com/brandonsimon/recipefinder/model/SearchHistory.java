package com.brandonsimon.recipefinder.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "search_history", indexes = @Index(name = "idx_history_user", columnList = "user_id, searched_at"))
public class SearchHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** Comma-separated, normalized ingredient list as searched. */
    @Column(nullable = false, length = 500)
    private String ingredients;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MealCategory category;

    @Column(name = "result_count", nullable = false)
    private int resultCount;

    @Column(name = "searched_at", nullable = false)
    private LocalDateTime searchedAt = LocalDateTime.now();

    protected SearchHistory() {
    }

    public SearchHistory(User user, String ingredients, MealCategory category, int resultCount) {
        this.user = user;
        this.ingredients = ingredients;
        this.category = category;
        this.resultCount = resultCount;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getIngredients() { return ingredients; }
    public MealCategory getCategory() { return category; }
    public int getResultCount() { return resultCount; }
    public LocalDateTime getSearchedAt() { return searchedAt; }
}
