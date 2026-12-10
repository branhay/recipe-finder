package com.brandonsimon.recipefinder.service;

import com.brandonsimon.recipefinder.model.MealCategory;
import com.brandonsimon.recipefinder.model.SearchHistory;
import com.brandonsimon.recipefinder.repository.SearchHistoryRepository;
import com.brandonsimon.recipefinder.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SearchHistoryService {

    private final SearchHistoryRepository historyRepository;
    private final UserRepository userRepository;

    public SearchHistoryService(SearchHistoryRepository historyRepository, UserRepository userRepository) {
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void record(String username, List<String> ingredients, MealCategory category, int resultCount) {
        if (username == null || ingredients.isEmpty()) {
            return;
        }
        userRepository.findByUsername(username).ifPresent(user -> {
            String joined = String.join(", ", ingredients);
            if (joined.length() > 500) {
                joined = joined.substring(0, 500);
            }
            historyRepository.save(new SearchHistory(user, joined, category, resultCount));
        });
    }

    @Transactional(readOnly = true)
    public List<SearchHistory> recent(String username) {
        return userRepository.findByUsername(username)
                .map(historyRepository::findTop50ByUserOrderBySearchedAtDesc)
                .orElse(List.of());
    }

    @Transactional
    public void clear(String username) {
        userRepository.findByUsername(username).ifPresent(historyRepository::deleteAllByUser);
    }

    @Transactional
    public void deleteEntry(String username, Long id) {
        historyRepository.findById(id)
                .filter(h -> h.getUser().getUsername().equals(username))
                .ifPresent(historyRepository::delete);
    }

    /** The user's last few searches, shown on the home page as one-click repeats. */
    @Transactional(readOnly = true)
    public List<SearchHistory> lastFew(String username, int n) {
        List<SearchHistory> all = recent(username);
        return all.size() <= n ? all : List.copyOf(all.subList(0, n));
    }
}
